import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.databind.SerializationFeature
import com.fasterxml.jackson.module.kotlin.registerKotlinModule
import org.apache.commons.csv.CSVFormat
import org.apache.commons.csv.CSVParser
import java.io.File
import java.io.IOException
import java.awt.GraphicsEnvironment
import java.nio.charset.Charset
import java.nio.charset.UnsupportedCharsetException
import javax.swing.JDialog
import javax.swing.JFileChooser
import javax.swing.JFrame
import javax.swing.JLabel
import javax.swing.JOptionPane
import javax.swing.SwingConstants
import javax.swing.SwingUtilities
import kotlin.system.exitProcess

data class ConverterConfig(
    val csvPath: String,
    val outputDir: String,
    val delimiter: Char,
    val encoding: Charset,
    val selectedColumns: Set<String>
)

fun main(args: Array<String>) {
    println("CSV -> JSON конвертер")
    println("---------------------")

    try {
        if (args.isNotEmpty()) {
            val config = readConfigFromArgs(args)
            convertCsvToJson(config)
            return
        }

        if (!GraphicsEnvironment.isHeadless()) {
            runGuiMode()
            return
        }

        val config = readConfigInteractive()
        convertCsvToJson(config)
    } catch (e: IllegalArgumentException) {
        System.err.println("Ошибка: ${e.message}")
        exitProcess(1)
    } catch (e: Exception) {
        System.err.println("Непредвиденная ошибка: ${e.message}")
        exitProcess(1)
    }
}

private fun readConfigFromArgs(args: Array<String>): ConverterConfig {
    val values = mutableMapOf<String, String>()
    var i = 0

    while (i < args.size) {
        val current = args[i]
        require(current.startsWith("--")) { "Неизвестный аргумент: $current" }
        val key = current.removePrefix("--")
        require(i + 1 < args.size) { "Для аргумента --$key не указано значение" }
        values[key] = args[i + 1]
        i += 2
    }

    val csvPath = values["input"] ?: throw IllegalArgumentException("Требуется аргумент --input")
    val outputDir = values["output-dir"] ?: throw IllegalArgumentException("Требуется аргумент --output-dir")
    val delimiter = values["delimiter"]?.let {
        require(it.length == 1) { "Разделитель должен быть одним символом" }
        it.first()
    } ?: ','
    val encoding = parseEncoding(values["encoding"] ?: "UTF-8")
    val selectedColumns = values["columns"]
        ?.split(',')
        ?.map { it.trim() }
        ?.filter { it.isNotEmpty() }
        ?.toSet()
        ?: emptySet()

    return buildAndValidateConfig(csvPath, outputDir, delimiter, encoding, selectedColumns)
}

private fun readConfigInteractive(): ConverterConfig {
    val csvPath = prompt("Введите путь к CSV-файлу")
    val outputDirPath = prompt("Введите директорию для сохранения JSON")
    val delimiterInput = prompt("Введите символ-разделитель (Enter = ,)", allowEmpty = true)
    val delimiter = when {
        delimiterInput.isEmpty() -> ','
        delimiterInput.length == 1 -> delimiterInput.first()
        else -> throw IllegalArgumentException("Разделитель должен быть одним символом")
    }

    val encodingInput = prompt("Введите кодировку (Enter = UTF-8)", allowEmpty = true)
    val encoding = parseEncoding(if (encodingInput.isEmpty()) "UTF-8" else encodingInput)

    val columnsInput = prompt(
        "Введите список столбцов через запятую (Enter = все столбцы)",
        allowEmpty = true
    )

    val selectedColumns = columnsInput
        .split(',')
        .map { it.trim() }
        .filter { it.isNotEmpty() }
        .toSet()

    return buildAndValidateConfig(csvPath, outputDirPath, delimiter, encoding, selectedColumns)
}

private fun buildAndValidateConfig(
    csvPath: String,
    outputDirPath: String,
    delimiter: Char,
    encoding: Charset,
    selectedColumns: Set<String>
): ConverterConfig {
    val csvFile = File(csvPath)
    require(csvFile.exists() && csvFile.isFile) { "CSV-файл не найден: $csvPath" }

    val outputDir = File(outputDirPath)
    if (!outputDir.exists()) {
        require(outputDir.mkdirs()) { "Не удалось создать директорию: $outputDirPath" }
    }
    require(outputDir.isDirectory) { "Путь не является директорией: $outputDirPath" }

    return ConverterConfig(csvPath, outputDirPath, delimiter, encoding, selectedColumns)
}

private fun parseEncoding(name: String): Charset {
    return try {
        Charset.forName(name)
    } catch (_: UnsupportedCharsetException) {
        throw IllegalArgumentException("Неизвестная кодировка: $name")
    }
}

private fun convertCsvToJson(
    config: ConverterConfig,
    progressListener: (Int) -> Unit = {}
): File {
    val csvFile = File(config.csvPath)
    val outputDir = File(config.outputDir)
    val outputFile = File(outputDir, "${csvFile.nameWithoutExtension}.json")

    println("Начало конвертации...")
    println("Файл: ${csvFile.absolutePath}")
    println("Разделитель: '${config.delimiter}'")
    println("Кодировка: ${config.encoding.name()}")

    val format = CSVFormat.DEFAULT.builder()
        .setDelimiter(config.delimiter)
        .setHeader()
        .setSkipHeaderRecord(true)
        .setIgnoreEmptyLines(true)
        .setTrim(true)
        .build()

    csvFile.reader(config.encoding).use { reader ->
        CSVParser(reader, format).use { parser ->
            val headers = parser.headerMap.keys
            validateHeaders(headers)

            if (config.selectedColumns.isNotEmpty()) {
                val missingColumns = config.selectedColumns - headers
                require(missingColumns.isEmpty()) {
                    "Отсутствуют обязательные поля: ${missingColumns.joinToString(", ")}"
                }
            }

            val columnsToWrite = if (config.selectedColumns.isEmpty()) headers else config.selectedColumns
            val result = mutableListOf<Map<String, String>>()

            var processed = 0
            for (record in parser) {
                processed++

                if (record.size() != headers.size) {
                    throw IllegalArgumentException(
                        "Некорректный формат CSV: строка ${record.recordNumber} содержит " +
                            "${record.size()} полей, ожидалось ${headers.size}"
                    )
                }

                val row = mutableMapOf<String, String>()
                for (column in columnsToWrite) {
                    row[column] = record.get(column)
                }
                result.add(row)
                progressListener(processed)

                if (processed % 100 == 0) {
                    println("Прогресс: обработано $processed строк")
                }
            }

            val mapper = ObjectMapper()
                .registerKotlinModule()
                .enable(SerializationFeature.INDENT_OUTPUT)

            mapper.writeValue(outputFile, result)
            println("Завершено: обработано $processed строк")
            println("JSON сохранен: ${outputFile.absolutePath}")
            return outputFile
        }
    }
}

private fun validateHeaders(headers: Set<String>) {
    require(headers.isNotEmpty()) {
        "Некорректный формат CSV: отсутствует строка заголовков"
    }

    val emptyHeaderExists = headers.any { it.isBlank() }
    require(!emptyHeaderExists) {
        "Некорректный формат CSV: найдено пустое имя столбца"
    }
}

private fun prompt(message: String, allowEmpty: Boolean = false): String {
    while (true) {
        print("$message: ")
        val input = readlnOrNull()?.trim()
            ?: throw IOException("Не удалось прочитать ввод пользователя")

        if (allowEmpty || input.isNotEmpty()) return input
        println("Значение не может быть пустым")
    }
}

private fun runGuiMode() {
    val csvFile = chooseCsvFile() ?: return
    val outputDir = chooseOutputDirectory() ?: return

    val delimiterInput = askInput("Введите символ-разделитель", ",") ?: return
    require(delimiterInput.length == 1) { "Разделитель должен быть одним символом" }
    val delimiter = delimiterInput.first()

    val encodingInput = askInput("Введите кодировку", "UTF-8") ?: return
    val encoding = parseEncoding(encodingInput)

    val headers = readHeaders(csvFile, delimiter, encoding)
    val columnsPrompt = "Введите столбцы через запятую (пусто = все)\nДоступно: ${headers.joinToString(", ")}"
    val columnsInput = askInput(columnsPrompt, "") ?: return

    val selectedColumns = columnsInput
        .split(',')
        .map { it.trim() }
        .filter { it.isNotEmpty() }
        .toSet()

    val config = buildAndValidateConfig(
        csvPath = csvFile.absolutePath,
        outputDirPath = outputDir.absolutePath,
        delimiter = delimiter,
        encoding = encoding,
        selectedColumns = selectedColumns
    )

    val progressDialog = ConversionProgressDialog()
    progressDialog.showDialog()

    Thread {
        try {
            val outputFile = convertCsvToJson(config) { processed ->
                if (processed % 50 == 0) {
                    progressDialog.update("Обработано строк: $processed")
                }
            }
            progressDialog.close()
            SwingUtilities.invokeLater {
                JOptionPane.showMessageDialog(
                    null,
                    "Конвертация завершена.\nJSON сохранен: ${outputFile.absolutePath}",
                    "Готово",
                    JOptionPane.INFORMATION_MESSAGE
                )
            }
        } catch (e: Exception) {
            progressDialog.close()
            SwingUtilities.invokeLater {
                JOptionPane.showMessageDialog(
                    null,
                    e.message ?: "Ошибка конвертации",
                    "Ошибка",
                    JOptionPane.ERROR_MESSAGE
                )
            }
        }
    }.start()
}

private fun readHeaders(csvFile: File, delimiter: Char, encoding: Charset): Set<String> {
    val format = CSVFormat.DEFAULT.builder()
        .setDelimiter(delimiter)
        .setHeader()
        .setSkipHeaderRecord(true)
        .setIgnoreEmptyLines(true)
        .setTrim(true)
        .build()

    csvFile.reader(encoding).use { reader ->
        CSVParser(reader, format).use { parser ->
            val headers = parser.headerMap.keys
            validateHeaders(headers)
            return headers
        }
    }
}

private fun askInput(message: String, defaultValue: String): String? {
    val value = JOptionPane.showInputDialog(
        null,
        message,
        defaultValue
    ) ?: return null
    return value.trim()
}

private fun chooseCsvFile(): File? {
    val chooser = JFileChooser().apply {
        dialogTitle = "Выберите CSV-файл"
        fileSelectionMode = JFileChooser.FILES_ONLY
    }

    val result = chooser.showOpenDialog(null)
    if (result != JFileChooser.APPROVE_OPTION) return null

    val file = chooser.selectedFile
    require(file.exists() && file.isFile) { "CSV-файл не найден: ${file.absolutePath}" }
    return file
}

private fun chooseOutputDirectory(): File? {
    val chooser = JFileChooser().apply {
        dialogTitle = "Выберите директорию для JSON"
        fileSelectionMode = JFileChooser.DIRECTORIES_ONLY
    }

    val result = chooser.showOpenDialog(null)
    if (result != JFileChooser.APPROVE_OPTION) return null

    val directory = chooser.selectedFile
    require(directory.exists() && directory.isDirectory) {
        "Некорректная директория: ${directory.absolutePath}"
    }
    return directory
}

private class ConversionProgressDialog {
    private val label = JLabel("Подготовка...", SwingConstants.CENTER)
    private val dialog = JDialog(null as JFrame?, "Конвертация CSV -> JSON", false).apply {
        setSize(380, 120)
        setLocationRelativeTo(null)
        add(label)
        defaultCloseOperation = JDialog.DO_NOTHING_ON_CLOSE
    }

    fun showDialog() {
        SwingUtilities.invokeLater { dialog.isVisible = true }
    }

    fun update(message: String) {
        SwingUtilities.invokeLater { label.text = message }
    }

    fun close() {
        SwingUtilities.invokeLater { dialog.dispose() }
    }
}
