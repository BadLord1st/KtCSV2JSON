import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import com.fasterxml.jackson.databind.SerializationFeature
import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import com.fasterxml.jackson.module.kotlin.readValue
import com.googlecode.lanterna.TerminalSize
import com.googlecode.lanterna.gui2.BasicWindow
import com.googlecode.lanterna.gui2.Button
import com.googlecode.lanterna.gui2.ComboBox
import com.googlecode.lanterna.gui2.Direction
import com.googlecode.lanterna.gui2.EmptySpace
import com.googlecode.lanterna.gui2.GridLayout
import com.googlecode.lanterna.gui2.Label
import com.googlecode.lanterna.gui2.LinearLayout
import com.googlecode.lanterna.gui2.MultiWindowTextGUI
import com.googlecode.lanterna.gui2.Panel
import com.googlecode.lanterna.gui2.Window
import com.googlecode.lanterna.gui2.dialogs.MessageDialog
import com.googlecode.lanterna.gui2.dialogs.TextInputDialog
import com.googlecode.lanterna.screen.TerminalScreen
import com.googlecode.lanterna.terminal.DefaultTerminalFactory
import com.googlecode.lanterna.terminal.Terminal
import com.googlecode.lanterna.terminal.swing.SwingTerminalFrame
import java.io.File
import java.io.IOException
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import kotlin.math.abs
import javax.swing.JComboBox
import javax.swing.JOptionPane
import javax.swing.JScrollPane
import javax.swing.JTextArea

private val DATE_FORMAT: DateTimeFormatter = DateTimeFormatter.ofPattern("dd.MM.yyyy")
private const val STORAGE_FILE = "food-diary.json"
private const val PAGE_SIZE = 3

fun main() {
    FoodDiaryTuiApp().run()
}

class FoodDiaryTuiApp {
    private val mapper = jacksonObjectMapper()
        .findAndRegisterModules()
        .enable(SerializationFeature.INDENT_OUTPUT)

    private val state: AppState = loadState()

    fun run() {
        val (terminal, usesEmulator) = try {
            DefaultTerminalFactory()
                .setForceTextTerminal(true)
                .setPreferTerminalEmulator(false)
                .createTerminal() to false
        } catch (e: IOException) {
            println("Текущий tty недоступен (${e.message}). Запускаю кликабельный Swing-интерфейс.")
            SwingFoodDiaryApp(state) { saveState() }.run()
            return
        }

        val screen = TerminalScreen(terminal)
        screen.startScreen()
        screen.cursorPosition = null
        if (usesEmulator && terminal is SwingTerminalFrame) {
            terminal.requestFocus()
            terminal.requestFocusInWindow()
        }

        try {
            val gui = MultiWindowTextGUI(screen)
            openMainWindow(gui)
        } finally {
            saveState()
            screen.stopScreen()
            if (usesEmulator && terminal is SwingTerminalFrame) {
                terminal.dispose()
            }
        }
    }

    private fun openMainWindow(gui: MultiWindowTextGUI) {
        val window = BasicWindow("Пищевой дневник")
        window.setHints(listOf(Window.Hint.CENTERED))

        val panel = Panel(LinearLayout(Direction.VERTICAL))
        panel.addComponent(Label("TUI-версия дневника питания"))
        panel.addComponent(EmptySpace(TerminalSize(1, 1)))

        panel.addComponent(Button("1. Ввести приём пищи") { inputMeal(gui) })
        panel.addComponent(Button("2. Просмотреть отчёт за день") { showDailyReport(gui) })
        panel.addComponent(Button("3. Управление продуктами") { openProductMenu(gui) })
        panel.addComponent(Button("4. Настроить профиль") { setupProfile(gui) })
        panel.addComponent(Button("5. История и отчёт за неделю") { showWeeklyHistory(gui) })
        panel.addComponent(Button("6. Сохранить и выйти") {
            saveState()
            window.close()
        })

        window.component = panel
        gui.addWindowAndWait(window)
    }

    private fun inputMeal(gui: MultiWindowTextGUI) {
        val date = askDate(gui, "Дата", "Введите дату (дд.мм.гггг), пусто = сегодня", allowEmpty = true) ?: LocalDate.now()
        val mealType = chooseMealType(gui) ?: return

        val items = mutableListOf<MealItem>()
        while (true) {
            val product = chooseProduct(gui) ?: return
            val grams = askInt(gui, "Количество", "Количество (г)", 1, 5000) ?: return
            items += MealItem(productName = product.name, quantity = grams)

            if (!askYesNo(gui, "Добавить", "Добавить ещё продукт в этот приём пищи?")) break
        }

        if (items.isEmpty()) {
            info(gui, "Ввод", "Список продуктов пуст. Приём пищи не добавлен.")
            return
        }

        val daily = state.records.getOrPut(date) { DailyRecord(date = date, meals = mutableListOf()) }
        val meal = daily.meals.firstOrNull { it.type == mealType }
        if (meal == null) {
            daily.meals += Meal(type = mealType, items = items)
        } else {
            meal.items += items
        }

        info(gui, "Готово", "Приём пищи сохранён: ${mealType.title} за ${date.format(DATE_FORMAT)}")
    }

    private fun showDailyReport(gui: MultiWindowTextGUI) {
        val date = askDate(gui, "Отчёт", "Введите дату (дд.мм.гггг), пусто = сегодня", allowEmpty = true) ?: LocalDate.now()
        val daily = state.records[date]

        if (daily == null || daily.meals.isEmpty()) {
            info(gui, "Отчёт", "Записей за ${date.format(DATE_FORMAT)} нет")
            return
        }

        val text = buildString {
            appendLine("Отчёт за ${date.format(DATE_FORMAT)}")
            appendLine()
            daily.meals.sortedBy { it.type.order }.forEach { meal ->
                appendLine("${meal.type.title}:")
                if (meal.items.isEmpty()) {
                    appendLine("- Нет записей")
                } else {
                    meal.items.forEach { item ->
                        val product = findProductByName(item.productName)
                        if (product == null) {
                            appendLine("- ${item.productName} (${item.quantity}г): продукт отсутствует")
                        } else {
                            val stats = NutritionCalculator.itemStats(product, item.quantity)
                            appendLine(
                                "- ${item.productName} (${item.quantity}г): ${stats.totalCalories.f1()} ккал, " +
                                    "Б:${stats.totalProtein.f1()} Ж:${stats.totalFat.f1()} У:${stats.totalCarbs.f1()}"
                            )
                        }
                    }
                }
                appendLine()
            }

            append(buildTotalsBlock(NutritionCalculator.dailyStats(daily, state.products)))
        }

        info(gui, "Отчёт за день", text)
    }

    private fun openProductMenu(gui: MultiWindowTextGUI) {
        val window = BasicWindow("Управление продуктами")
        window.setHints(listOf(Window.Hint.CENTERED))

        val panel = Panel(LinearLayout(Direction.VERTICAL))
        panel.addComponent(Button("Показать список") { showProducts(gui) })
        panel.addComponent(Button("Добавить продукт") { addProduct(gui) })
        panel.addComponent(Button("Редактировать продукт") { editProduct(gui) })
        panel.addComponent(Button("Удалить продукт") { deleteProduct(gui) })
        panel.addComponent(Button("Назад") { window.close() })

        window.component = panel
        gui.addWindowAndWait(window)
    }

    private fun showProducts(gui: MultiWindowTextGUI) {
        if (state.products.isEmpty()) {
            info(gui, "Продукты", "Справочник пуст")
            return
        }

        val text = buildString {
            appendLine("Список продуктов (${state.products.size}):")
            appendLine()
            state.products.sortedBy { it.name.lowercase() }.forEachIndexed { i, p ->
                appendLine(
                    "${i + 1}. ${p.name}: ${p.calories.f1()} ккал/100г, " +
                        "Б:${p.protein.f1()} Ж:${p.fat.f1()} У:${p.carbs.f1()}"
                )
            }
        }
        info(gui, "Продукты", text)
    }

    private fun addProduct(gui: MultiWindowTextGUI) {
        val name = askRequiredText(gui, "Добавление продукта", "Название") ?: return
        if (findProductByName(name) != null) {
            info(gui, "Ошибка", "Продукт с таким названием уже существует")
            return
        }

        val calories = askDouble(gui, "Добавление продукта", "Калории (ккал/100г)", 0.0, 1500.0) ?: return
        val protein = askDouble(gui, "Добавление продукта", "Белки (г/100г)", 0.0, 100.0) ?: return
        val fat = askDouble(gui, "Добавление продукта", "Жиры (г/100г)", 0.0, 100.0) ?: return
        val carbs = askDouble(gui, "Добавление продукта", "Углеводы (г/100г)", 0.0, 100.0) ?: return

        state.products += Product(name.trim(), calories, protein, fat, carbs)
        info(gui, "Готово", "Продукт добавлен")
    }

    private fun editProduct(gui: MultiWindowTextGUI) {
        val product = chooseProduct(gui) ?: return

        val newNameRaw = askText(gui, "Редактирование", "Новое название (пусто = без изменений)", "") ?: return
        val newName = if (newNameRaw.isBlank()) product.name else newNameRaw.trim()

        if (!newName.equals(product.name, ignoreCase = true) && findProductByName(newName) != null) {
            info(gui, "Ошибка", "Продукт с таким названием уже существует")
            return
        }

        val calories = askOptionalDouble(gui, "Редактирование", "Калории (${product.calories.f1()})", 0.0, 1500.0) ?: product.calories
        val protein = askOptionalDouble(gui, "Редактирование", "Белки (${product.protein.f1()})", 0.0, 100.0) ?: product.protein
        val fat = askOptionalDouble(gui, "Редактирование", "Жиры (${product.fat.f1()})", 0.0, 100.0) ?: product.fat
        val carbs = askOptionalDouble(gui, "Редактирование", "Углеводы (${product.carbs.f1()})", 0.0, 100.0) ?: product.carbs

        val oldName = product.name
        product.name = newName
        product.calories = calories
        product.protein = protein
        product.fat = fat
        product.carbs = carbs

        if (!oldName.equals(newName, ignoreCase = true)) {
            state.records.values.forEach { daily ->
                daily.meals.forEach { meal ->
                    meal.items.filter { it.productName.equals(oldName, ignoreCase = true) }
                        .forEach { it.productName = newName }
                }
            }
        }

        info(gui, "Готово", "Продукт обновлён")
    }

    private fun deleteProduct(gui: MultiWindowTextGUI) {
        val product = chooseProduct(gui) ?: return

        val inUse = state.records.values.any { daily ->
            daily.meals.any { meal -> meal.items.any { it.productName.equals(product.name, ignoreCase = true) } }
        }

        if (inUse) {
            info(gui, "Удаление", "Удаление запрещено: продукт используется в записях")
            return
        }

        if (!askYesNo(gui, "Удаление", "Удалить продукт '${product.name}'?")) return
        state.products.remove(product)
        info(gui, "Готово", "Продукт удалён")
    }

    private fun setupProfile(gui: MultiWindowTextGUI) {
        val age = askInt(gui, "Профиль", "Возраст (лет)", 10, 120) ?: return
        val gender = chooseGender(gui) ?: return
        val weight = askDouble(gui, "Профиль", "Вес (кг)", 20.0, 400.0) ?: return
        val height = askDouble(gui, "Профиль", "Рост (см)", 100.0, 260.0) ?: return
        val activity = chooseActivity(gui) ?: return

        val profile = UserProfile(age, gender, weight, height, activity)
        state.profile = profile

        val targets = NutritionCalculator.targets(profile)
        info(
            gui,
            "Профиль сохранён",
            "Норма калорий: ${targets.calories.f1()} ккал/сутки\n" +
                "Б: ${targets.protein.min.f1()}-${targets.protein.max.f1()} г\n" +
                "Ж: ${targets.fat.min.f1()}-${targets.fat.max.f1()} г\n" +
                "У: ${targets.carbs.min.f1()}-${targets.carbs.max.f1()} г"
        )
    }

    private fun showWeeklyHistory(gui: MultiWindowTextGUI) {
        val reference = askDate(gui, "Неделя", "Дата недели (дд.мм.гггг), пусто = текущая", allowEmpty = true) ?: LocalDate.now()
        val weekStart = reference.with(DayOfWeek.MONDAY)
        val weekDates = (0..6).map { weekStart.plusDays(it.toLong()) }
        val records = weekDates.mapNotNull { state.records[it] }.sortedBy { it.date }

        if (records.isEmpty()) {
            info(gui, "Неделя", "Записей за период ${weekStart.format(DATE_FORMAT)} - ${weekStart.plusDays(6).format(DATE_FORMAT)} нет")
            return
        }

        records.chunked(PAGE_SIZE).forEachIndexed { index, page ->
            val pageText = buildString {
                appendLine("Период: ${weekStart.format(DATE_FORMAT)} - ${weekStart.plusDays(6).format(DATE_FORMAT)}")
                appendLine("Страница ${index + 1}/${records.chunked(PAGE_SIZE).size}")
                appendLine()
                page.forEach { daily ->
                    val stats = NutritionCalculator.dailyStats(daily, state.products)
                    appendLine(
                        "${daily.date.format(DATE_FORMAT)}: ${stats.totalCalories.f1()} ккал, " +
                            "Б:${stats.totalProtein.f1()} Ж:${stats.totalFat.f1()} У:${stats.totalCarbs.f1()}"
                    )
                }
            }
            info(gui, "История недели", pageText)
        }

        val weekly = NutritionCalculator.weeklyStats(records, state.products)
        val statText = buildString {
            appendLine("Средняя калорийность: ${weekly.average.totalCalories.f1()} ккал")
            appendLine(
                "Средние БЖУ: Б ${weekly.average.totalProtein.f1()} г, " +
                    "Ж ${weekly.average.totalFat.f1()} г, У ${weekly.average.totalCarbs.f1()} г"
            )
            appendLine("Динамика: ${weekly.trend}")

            state.profile?.let { profile ->
                val targets = NutritionCalculator.targets(profile)
                val status = statusBySingleTarget(weekly.average.totalCalories, targets.calories, 0.10, 0.20)
                appendLine("Сравнение с нормой калорий: ${status.icon} ${status.text}")
            }
        }

        info(gui, "Статистика недели", statText)
    }

    private fun buildTotalsBlock(total: NutritionStats): String {
        return buildString {
            appendLine("Итого за день:")
            appendLine("Калории: ${total.totalCalories.f1()} ккал")
            appendLine("Белки: ${total.totalProtein.f1()} г")
            appendLine("Жиры: ${total.totalFat.f1()} г")
            appendLine("Углеводы: ${total.totalCarbs.f1()} г")

            val profile = state.profile
            if (profile == null) {
                appendLine("Профиль не настроен. Нормы и рекомендации недоступны.")
                return@buildString
            }

            val targets = NutritionCalculator.targets(profile)
            appendLine()
            appendLine("Норма калорий: ${targets.calories.f1()} ккал")
            appendLine("Норма белков: ${targets.protein.min.f1()}-${targets.protein.max.f1()} г")
            appendLine("Норма жиров: ${targets.fat.min.f1()}-${targets.fat.max.f1()} г")
            appendLine("Норма углеводов: ${targets.carbs.min.f1()}-${targets.carbs.max.f1()} г")

            val cal = statusBySingleTarget(total.totalCalories, targets.calories, 0.10, 0.20)
            val p = statusByRange(total.totalProtein, targets.protein)
            val f = statusByRange(total.totalFat, targets.fat)
            val c = statusByRange(total.totalCarbs, targets.carbs)

            appendLine()
            appendLine("Статус:")
            appendLine("Калории: ${cal.icon} ${cal.text}")
            appendLine("Белки: ${p.icon} ${p.text}")
            appendLine("Жиры: ${f.icon} ${f.text}")
            appendLine("Углеводы: ${c.icon} ${c.text}")

            val recs = NutritionCalculator.recommendations(total, targets)
            if (recs.isNotEmpty()) {
                appendLine()
                appendLine("Рекомендации:")
                recs.forEach { appendLine("- $it") }
            }
        }
    }

    private fun statusBySingleTarget(value: Double, target: Double, warnRatio: Double, criticalRatio: Double): MetricStatus {
        val diff = if (target == 0.0) 0.0 else (value - target) / target
        return when {
            abs(diff) <= warnRatio -> MetricStatus("в норме", "[OK]")
            abs(diff) <= criticalRatio -> MetricStatus("умеренное отклонение", "[WARN]")
            else -> MetricStatus("критическое отклонение", "[CRIT]")
        }
    }

    private fun statusByRange(value: Double, range: TargetRange): MetricStatus {
        if (value in range.min..range.max) return MetricStatus("в норме", "[OK]")

        val nearLower = value < range.min && value >= range.min * 0.8
        val nearUpper = value > range.max && value <= range.max * 1.2
        return if (nearLower || nearUpper) {
            MetricStatus("умеренное отклонение", "[WARN]")
        } else {
            MetricStatus("критическое отклонение", "[CRIT]")
        }
    }

    private fun chooseMealType(gui: MultiWindowTextGUI): MealType? {
        return chooseFromList(gui, "Тип приёма пищи", MealType.entries.map { it.title to it })
    }

    private fun chooseGender(gui: MultiWindowTextGUI): Gender? {
        return chooseFromList(gui, "Пол", Gender.entries.map { it.title to it })
    }

    private fun chooseActivity(gui: MultiWindowTextGUI): ActivityLevel? {
        return chooseFromList(gui, "Активность", ActivityLevel.entries.map { "${it.title} (${it.coefficient})" to it })
    }

    private fun chooseProduct(gui: MultiWindowTextGUI): Product? {
        if (state.products.isEmpty()) {
            info(gui, "Продукты", "Справочник пуст")
            return null
        }
        return chooseFromList(gui, "Выберите продукт", state.products.sortedBy { it.name }.map { it.name to it })
    }

    private fun <T> chooseFromList(gui: MultiWindowTextGUI, title: String, options: List<Pair<String, T>>): T? {
        if (options.isEmpty()) return null

        val window = BasicWindow(title)
        window.setHints(listOf(Window.Hint.CENTERED))

        val panel = Panel(GridLayout(1))
        val combo = ComboBox<String>()
        options.forEach { combo.addItem(it.first) }
        panel.addComponent(combo)

        var selected: T? = null
        val buttons = Panel(LinearLayout(Direction.HORIZONTAL))
        buttons.addComponent(Button("OK") {
            selected = options[combo.selectedIndex].second
            window.close()
        })
        buttons.addComponent(Button("Отмена") { window.close() })

        panel.addComponent(EmptySpace(TerminalSize(1, 1)))
        panel.addComponent(buttons)
        window.component = panel

        gui.addWindowAndWait(window)
        return selected
    }

    private fun askText(gui: MultiWindowTextGUI, title: String, description: String, initial: String = ""): String? {
        return TextInputDialog.showDialog(gui, title, description, initial)
    }

    private fun askRequiredText(gui: MultiWindowTextGUI, title: String, description: String): String? {
        while (true) {
            val value = askText(gui, title, description) ?: return null
            if (value.trim().isNotEmpty()) return value.trim()
            info(gui, "Ошибка", "Значение не может быть пустым")
        }
    }

    private fun askInt(gui: MultiWindowTextGUI, title: String, description: String, min: Int, max: Int): Int? {
        while (true) {
            val raw = askText(gui, title, "$description ($min..$max)") ?: return null
            val parsed = raw.trim().toIntOrNull()
            if (parsed != null && parsed in min..max) return parsed
            info(gui, "Ошибка", "Введите целое число от $min до $max")
        }
    }

    private fun askDouble(gui: MultiWindowTextGUI, title: String, description: String, min: Double, max: Double): Double? {
        while (true) {
            val value = askOptionalDouble(gui, title, description, min, max, allowBlank = false)
            if (value != null) return value
            info(gui, "Ошибка", "Введите число от ${min.f1()} до ${max.f1()}")
        }
    }

    private fun askOptionalDouble(gui: MultiWindowTextGUI, title: String, description: String, min: Double, max: Double): Double? {
        return askOptionalDouble(gui, title, "$description (пусто = без изменений)", min, max, allowBlank = true)
    }

    private fun askOptionalDouble(
        gui: MultiWindowTextGUI,
        title: String,
        description: String,
        min: Double,
        max: Double,
        allowBlank: Boolean
    ): Double? {
        while (true) {
            val raw = askText(gui, title, description) ?: return null
            val normalized = raw.trim().replace(',', '.')
            if (normalized.isEmpty() && allowBlank) return null

            val parsed = normalized.toDoubleOrNull()
            if (parsed != null && parsed in min..max) return parsed
            if (!allowBlank) return null
            info(gui, "Ошибка", "Введите число от ${min.f1()} до ${max.f1()} или оставьте поле пустым")
        }
    }

    private fun askDate(gui: MultiWindowTextGUI, title: String, description: String, allowEmpty: Boolean): LocalDate? {
        while (true) {
            val raw = askText(gui, title, description) ?: return null
            val trimmed = raw.trim()
            if (allowEmpty && trimmed.isEmpty()) return null
            try {
                return LocalDate.parse(trimmed, DATE_FORMAT)
            } catch (_: DateTimeParseException) {
                info(gui, "Ошибка", "Некорректная дата. Формат: дд.мм.гггг")
            }
        }
    }

    private fun askYesNo(gui: MultiWindowTextGUI, title: String, question: String): Boolean {
        val window = BasicWindow(title)
        window.setHints(listOf(Window.Hint.CENTERED))

        val panel = Panel(LinearLayout(Direction.VERTICAL))
        panel.addComponent(Label(question))
        panel.addComponent(EmptySpace(TerminalSize(1, 1)))

        var answer = false
        val buttons = Panel(LinearLayout(Direction.HORIZONTAL))
        buttons.addComponent(Button("Да") {
            answer = true
            window.close()
        })
        buttons.addComponent(Button("Нет") {
            answer = false
            window.close()
        })

        panel.addComponent(buttons)
        window.component = panel
        gui.addWindowAndWait(window)

        return answer
    }

    private fun info(gui: MultiWindowTextGUI, title: String, text: String) {
        MessageDialog.showMessageDialog(gui, title, text)
    }

    private fun findProductByName(name: String): Product? =
        state.products.firstOrNull { it.name.equals(name.trim(), ignoreCase = true) }

    private fun loadState(): AppState {
        val file = File(STORAGE_FILE)
        if (!file.exists()) return AppState(products = defaultProducts().toMutableList())

        return try {
            val loaded: AppState = mapper.readValue(file)
            val products = if (loaded.products.isEmpty()) defaultProducts().toMutableList() else loaded.products
            loaded.copy(products = products)
        } catch (e: Exception) {
            println("Не удалось загрузить данные (${e.message}). Загружены значения по умолчанию.")
            AppState(products = defaultProducts().toMutableList())
        }
    }

    private fun saveState() {
        mapper.writeValue(File(STORAGE_FILE), state)
    }
}

class SwingFoodDiaryApp(
    private val state: AppState,
    private val onSave: () -> Unit
) {
    fun run() {
        while (true) {
            val action = JOptionPane.showOptionDialog(
                null,
                "Пищевой дневник",
                "Главное меню",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.PLAIN_MESSAGE,
                null,
                arrayOf(
                    "1. Ввести приём пищи",
                    "2. Просмотреть отчёт за день",
                    "3. Управление продуктами",
                    "4. Настроить профиль",
                    "5. История и отчёт за неделю",
                    "6. Сохранить и выйти"
                ),
                null
            )

            when (action) {
                0 -> inputMeal()
                1 -> showDailyReport()
                2 -> manageProducts()
                3 -> setupProfile()
                4 -> showWeeklyHistory()
                else -> {
                    onSave()
                    return
                }
            }
        }
    }

    private fun inputMeal() {
        val date = askDate("Введите дату (дд.мм.гггг), пусто = сегодня", allowEmpty = true) ?: LocalDate.now()
        val mealType = chooseEnum("Тип приёма пищи", MealType.entries.map { it.title to it }) ?: return

        val items = mutableListOf<MealItem>()
        while (true) {
            val product = chooseProduct() ?: return
            val grams = askInt("Количество (г)", 1, 5000) ?: return
            items += MealItem(product.name, grams)
            if (!askYesNo("Добавить ещё продукт в этот приём пищи?")) break
        }

        if (items.isEmpty()) {
            info("Список продуктов пуст. Приём пищи не добавлен.")
            return
        }

        val daily = state.records.getOrPut(date) { DailyRecord(date = date, meals = mutableListOf()) }
        val existing = daily.meals.firstOrNull { it.type == mealType }
        if (existing == null) {
            daily.meals += Meal(type = mealType, items = items)
        } else {
            existing.items += items
        }

        info("Приём пищи сохранён: ${mealType.title} за ${date.format(DATE_FORMAT)}")
    }

    private fun showDailyReport() {
        val date = askDate("Введите дату отчёта (дд.мм.гггг), пусто = сегодня", allowEmpty = true) ?: LocalDate.now()
        val daily = state.records[date]
        if (daily == null || daily.meals.isEmpty()) {
            info("Записей за ${date.format(DATE_FORMAT)} нет")
            return
        }

        val text = buildString {
            appendLine("Отчёт за ${date.format(DATE_FORMAT)}")
            appendLine()
            daily.meals.sortedBy { it.type.order }.forEach { meal ->
                appendLine("${meal.type.title}:")
                meal.items.forEach { item ->
                    val product = findProduct(item.productName)
                    if (product == null) {
                        appendLine("- ${item.productName} (${item.quantity}г): продукт отсутствует")
                    } else {
                        val stats = NutritionCalculator.itemStats(product, item.quantity)
                        appendLine(
                            "- ${item.productName} (${item.quantity}г): ${stats.totalCalories.f1()} ккал, " +
                                "Б:${stats.totalProtein.f1()} Ж:${stats.totalFat.f1()} У:${stats.totalCarbs.f1()}"
                        )
                    }
                }
                appendLine()
            }

            val total = NutritionCalculator.dailyStats(daily, state.products)
            appendLine("Итого за день:")
            appendLine("Калории: ${total.totalCalories.f1()} ккал")
            appendLine("Белки: ${total.totalProtein.f1()} г")
            appendLine("Жиры: ${total.totalFat.f1()} г")
            appendLine("Углеводы: ${total.totalCarbs.f1()} г")
        }

        infoScrollable(text)
    }

    private fun manageProducts() {
        while (true) {
            val action = JOptionPane.showOptionDialog(
                null,
                "Управление продуктами",
                "Продукты",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.PLAIN_MESSAGE,
                null,
                arrayOf("Показать список", "Добавить", "Редактировать", "Удалить", "Назад"),
                null
            )
            when (action) {
                0 -> showProducts()
                1 -> addProduct()
                2 -> editProduct()
                3 -> deleteProduct()
                else -> return
            }
        }
    }

    private fun showProducts() {
        if (state.products.isEmpty()) {
            info("Справочник пуст")
            return
        }
        val text = buildString {
            state.products.sortedBy { it.name.lowercase() }.forEachIndexed { i, p ->
                appendLine(
                    "${i + 1}. ${p.name}: ${p.calories.f1()} ккал/100г, " +
                        "Б:${p.protein.f1()} Ж:${p.fat.f1()} У:${p.carbs.f1()}"
                )
            }
        }
        infoScrollable(text)
    }

    private fun addProduct() {
        val name = askRequired("Название продукта") ?: return
        if (findProduct(name) != null) {
            info("Продукт уже существует")
            return
        }
        val calories = askDouble("Калории (ккал/100г)", 0.0, 1500.0) ?: return
        val protein = askDouble("Белки (г/100г)", 0.0, 100.0) ?: return
        val fat = askDouble("Жиры (г/100г)", 0.0, 100.0) ?: return
        val carbs = askDouble("Углеводы (г/100г)", 0.0, 100.0) ?: return

        state.products += Product(name.trim(), calories, protein, fat, carbs)
        info("Продукт добавлен")
    }

    private fun editProduct() {
        val product = chooseProduct() ?: return
        val newName = askOptional("Новое название (пусто = без изменений)")?.ifBlank { product.name } ?: return
        if (!newName.equals(product.name, ignoreCase = true) && findProduct(newName) != null) {
            info("Продукт с таким названием уже существует")
            return
        }
        val calories = askOptionalDouble("Калории (${product.calories.f1()})", 0.0, 1500.0) ?: product.calories
        val protein = askOptionalDouble("Белки (${product.protein.f1()})", 0.0, 100.0) ?: product.protein
        val fat = askOptionalDouble("Жиры (${product.fat.f1()})", 0.0, 100.0) ?: product.fat
        val carbs = askOptionalDouble("Углеводы (${product.carbs.f1()})", 0.0, 100.0) ?: product.carbs

        val oldName = product.name
        product.name = newName
        product.calories = calories
        product.protein = protein
        product.fat = fat
        product.carbs = carbs

        if (!oldName.equals(newName, ignoreCase = true)) {
            state.records.values.forEach { daily ->
                daily.meals.forEach { meal ->
                    meal.items.filter { it.productName.equals(oldName, ignoreCase = true) }
                        .forEach { it.productName = newName }
                }
            }
        }
        info("Продукт обновлён")
    }

    private fun deleteProduct() {
        val product = chooseProduct() ?: return
        val inUse = state.records.values.any { d ->
            d.meals.any { m -> m.items.any { it.productName.equals(product.name, ignoreCase = true) } }
        }
        if (inUse) {
            info("Удаление запрещено: продукт используется в записях")
            return
        }
        if (!askYesNo("Удалить ${product.name}?")) return
        state.products.remove(product)
        info("Продукт удалён")
    }

    private fun setupProfile() {
        val age = askInt("Возраст (лет)", 10, 120) ?: return
        val gender = chooseEnum("Пол", Gender.entries.map { it.title to it }) ?: return
        val weight = askDouble("Вес (кг)", 20.0, 400.0) ?: return
        val height = askDouble("Рост (см)", 100.0, 260.0) ?: return
        val activity = chooseEnum("Активность", ActivityLevel.entries.map { "${it.title} (${it.coefficient})" to it }) ?: return

        val profile = UserProfile(age, gender, weight, height, activity)
        state.profile = profile
        val targets = NutritionCalculator.targets(profile)
        info(
            "Профиль сохранён.\n" +
                "Калории: ${targets.calories.f1()} ккал/сутки\n" +
                "Б: ${targets.protein.min.f1()}-${targets.protein.max.f1()} г\n" +
                "Ж: ${targets.fat.min.f1()}-${targets.fat.max.f1()} г\n" +
                "У: ${targets.carbs.min.f1()}-${targets.carbs.max.f1()} г"
        )
    }

    private fun showWeeklyHistory() {
        val ref = askDate("Дата недели (дд.мм.гггг), пусто = текущая", allowEmpty = true) ?: LocalDate.now()
        val weekStart = ref.with(DayOfWeek.MONDAY)
        val weekDates = (0..6).map { weekStart.plusDays(it.toLong()) }
        val records = weekDates.mapNotNull { state.records[it] }.sortedBy { it.date }
        if (records.isEmpty()) {
            info("Записей за неделю нет")
            return
        }

        val text = buildString {
            appendLine("Неделя ${weekStart.format(DATE_FORMAT)} - ${weekStart.plusDays(6).format(DATE_FORMAT)}")
            appendLine()
            records.forEach { daily ->
                val s = NutritionCalculator.dailyStats(daily, state.products)
                appendLine("${daily.date.format(DATE_FORMAT)}: ${s.totalCalories.f1()} ккал, Б:${s.totalProtein.f1()} Ж:${s.totalFat.f1()} У:${s.totalCarbs.f1()}")
            }
            val week = NutritionCalculator.weeklyStats(records, state.products)
            appendLine()
            appendLine("Средняя калорийность: ${week.average.totalCalories.f1()} ккал")
            appendLine("Средние БЖУ: Б ${week.average.totalProtein.f1()} Ж ${week.average.totalFat.f1()} У ${week.average.totalCarbs.f1()}")
            appendLine("Динамика: ${week.trend}")
        }
        infoScrollable(text)
    }

    private fun findProduct(name: String): Product? =
        state.products.firstOrNull { it.name.equals(name.trim(), ignoreCase = true) }

    private fun chooseProduct(): Product? =
        chooseEnum("Выберите продукт", state.products.sortedBy { it.name }.map { it.name to it })

    private fun <T> chooseEnum(title: String, options: List<Pair<String, T>>): T? {
        if (options.isEmpty()) return null
        val combo = JComboBox(options.map { it.first }.toTypedArray())
        val result = JOptionPane.showConfirmDialog(null, combo, title, JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE)
        if (result != JOptionPane.OK_OPTION) return null
        return options[combo.selectedIndex].second
    }

    private fun askYesNo(message: String): Boolean =
        JOptionPane.showConfirmDialog(null, message, "Подтверждение", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION

    private fun askRequired(prompt: String): String? {
        while (true) {
            val value = JOptionPane.showInputDialog(null, prompt, "Ввод", JOptionPane.PLAIN_MESSAGE) ?: return null
            val trimmed = value.trim()
            if (trimmed.isNotEmpty()) return trimmed
            info("Значение не может быть пустым")
        }
    }

    private fun askOptional(prompt: String): String? =
        JOptionPane.showInputDialog(null, prompt, "Ввод", JOptionPane.PLAIN_MESSAGE)

    private fun askInt(prompt: String, min: Int, max: Int): Int? {
        while (true) {
            val value = askOptional("$prompt ($min..$max)") ?: return null
            val parsed = value.trim().toIntOrNull()
            if (parsed != null && parsed in min..max) return parsed
            info("Введите целое число от $min до $max")
        }
    }

    private fun askDouble(prompt: String, min: Double, max: Double): Double? {
        while (true) {
            val value = askOptional("$prompt (${min.f1()}..${max.f1()})") ?: return null
            val parsed = value.trim().replace(',', '.').toDoubleOrNull()
            if (parsed != null && parsed in min..max) return parsed
            info("Введите число от ${min.f1()} до ${max.f1()}")
        }
    }

    private fun askOptionalDouble(prompt: String, min: Double, max: Double): Double? {
        while (true) {
            val value = askOptional("$prompt (пусто = без изменений)") ?: return null
            if (value.isBlank()) return null
            val parsed = value.trim().replace(',', '.').toDoubleOrNull()
            if (parsed != null && parsed in min..max) return parsed
            info("Введите число от ${min.f1()} до ${max.f1()} или пустое значение")
        }
    }

    private fun askDate(prompt: String, allowEmpty: Boolean): LocalDate? {
        while (true) {
            val raw = askOptional(prompt) ?: return null
            val value = raw.trim()
            if (allowEmpty && value.isEmpty()) return null
            try {
                return LocalDate.parse(value, DATE_FORMAT)
            } catch (_: DateTimeParseException) {
                info("Некорректная дата. Формат: дд.мм.гггг")
            }
        }
    }

    private fun info(text: String) {
        JOptionPane.showMessageDialog(null, text, "Пищевой дневник", JOptionPane.INFORMATION_MESSAGE)
    }

    private fun infoScrollable(text: String) {
        val area = JTextArea(text, 20, 80)
        area.isEditable = false
        area.caretPosition = 0
        JOptionPane.showMessageDialog(
            null,
            JScrollPane(area),
            "Пищевой дневник",
            JOptionPane.INFORMATION_MESSAGE
        )
    }
}

object NutritionCalculator {
    fun itemStats(product: Product, grams: Int): NutritionStats {
        val ratio = grams / 100.0
        return NutritionStats(
            totalCalories = product.calories * ratio,
            totalProtein = product.protein * ratio,
            totalFat = product.fat * ratio,
            totalCarbs = product.carbs * ratio
        )
    }

    fun dailyStats(record: DailyRecord, products: List<Product>): NutritionStats {
        val productMap = products.associateBy { it.name.lowercase() }
        var calories = 0.0
        var protein = 0.0
        var fat = 0.0
        var carbs = 0.0

        for (meal in record.meals) {
            for (item in meal.items) {
                val product = productMap[item.productName.lowercase()] ?: continue
                val stats = itemStats(product, item.quantity)
                calories += stats.totalCalories
                protein += stats.totalProtein
                fat += stats.totalFat
                carbs += stats.totalCarbs
            }
        }

        return NutritionStats(calories, protein, fat, carbs)
    }

    fun weeklyStats(records: List<DailyRecord>, products: List<Product>): WeeklyStats {
        val dayStats = records.map { dailyStats(it, products) }
        val avg = if (dayStats.isEmpty()) {
            NutritionStats()
        } else {
            val size = dayStats.size.toDouble()
            NutritionStats(
                totalCalories = dayStats.sumOf { it.totalCalories } / size,
                totalProtein = dayStats.sumOf { it.totalProtein } / size,
                totalFat = dayStats.sumOf { it.totalFat } / size,
                totalCarbs = dayStats.sumOf { it.totalCarbs } / size
            )
        }

        val trend = if (dayStats.size < 2) {
            "недостаточно данных"
        } else {
            val delta = dayStats.last().totalCalories - dayStats.first().totalCalories
            when {
                abs(delta) < 50.0 -> "стабильно"
                delta > 0 -> "рост (+${delta.f1()} ккал)"
                else -> "снижение (${delta.f1()} ккал)"
            }
        }

        return WeeklyStats(average = avg, trend = trend)
    }

    fun targets(profile: UserProfile): NutritionTargets {
        val base = when (profile.gender) {
            Gender.МУЖСКОЙ -> 10 * profile.weight + 6.25 * profile.height - 5 * profile.age + 5
            Gender.ЖЕНСКИЙ -> 10 * profile.weight + 6.25 * profile.height - 5 * profile.age - 161
        }
        val calories = base * profile.activityLevel.coefficient

        return NutritionTargets(
            calories = calories,
            protein = TargetRange((0.15 * calories) / 4.0, (0.25 * calories) / 4.0),
            fat = TargetRange((0.20 * calories) / 9.0, (0.35 * calories) / 9.0),
            carbs = TargetRange((0.45 * calories) / 4.0, (0.60 * calories) / 4.0)
        )
    }

    fun recommendations(stats: NutritionStats, targets: NutritionTargets): List<String> {
        val result = mutableListOf<String>()

        if (stats.totalCalories < targets.calories * 0.9) {
            result += "Увеличьте калорийность примерно на ${(targets.calories - stats.totalCalories).f1()} ккал."
        } else if (stats.totalCalories > targets.calories * 1.1) {
            result += "Снизьте калорийность примерно на ${(stats.totalCalories - targets.calories).f1()} ккал."
        }

        addMacroRecommendation("белка", stats.totalProtein, targets.protein, result)
        addMacroRecommendation("жиров", stats.totalFat, targets.fat, result)
        addMacroRecommendation("углеводов", stats.totalCarbs, targets.carbs, result)

        return result
    }

    private fun addMacroRecommendation(name: String, value: Double, range: TargetRange, sink: MutableList<String>) {
        when {
            value < range.min -> sink += "Добавьте ${"%.1f".format(range.min - value)} г $name."
            value > range.max -> sink += "Сократите ${"%.1f".format(value - range.max)} г $name."
        }
    }
}

@JsonIgnoreProperties(ignoreUnknown = true)
data class AppState(
    val products: MutableList<Product> = mutableListOf(),
    val records: MutableMap<LocalDate, DailyRecord> = mutableMapOf(),
    var profile: UserProfile? = null
)

data class Product(
    var name: String,
    var calories: Double,
    var protein: Double,
    var fat: Double,
    var carbs: Double
)

data class Meal(
    val type: MealType,
    val items: MutableList<MealItem> = mutableListOf()
)

data class MealItem(
    var productName: String,
    var quantity: Int
)

data class DailyRecord(
    val date: LocalDate,
    val meals: MutableList<Meal> = mutableListOf()
)

data class UserProfile(
    val age: Int,
    val gender: Gender,
    val weight: Double,
    val height: Double,
    val activityLevel: ActivityLevel
)

data class NutritionStats(
    val totalCalories: Double = 0.0,
    val totalProtein: Double = 0.0,
    val totalFat: Double = 0.0,
    val totalCarbs: Double = 0.0
)

data class NutritionTargets(
    val calories: Double,
    val protein: TargetRange,
    val fat: TargetRange,
    val carbs: TargetRange
)

data class TargetRange(
    val min: Double,
    val max: Double
)

data class WeeklyStats(
    val average: NutritionStats,
    val trend: String
)

data class MetricStatus(
    val text: String,
    val icon: String
)

enum class MealType(val title: String, val order: Int) {
    ЗАВТРАК("Завтрак", 1),
    ОБЕД("Обед", 2),
    УЖИН("Ужин", 3),
    ПЕРЕКУС("Перекус", 4)
}

enum class Gender(val title: String) {
    МУЖСКОЙ("Мужской"),
    ЖЕНСКИЙ("Женский")
}

enum class ActivityLevel(val title: String, val coefficient: Double) {
    НИЗКАЯ("Низкая", 1.2),
    СРЕДНЯЯ("Средняя", 1.55),
    ВЫСОКАЯ("Высокая", 1.9)
}

private fun Double.f1(): String = "%.1f".format(this)

private fun defaultProducts(): List<Product> = listOf(
    Product("Гречка", 343.0, 13.3, 3.4, 71.5),
    Product("Рис", 344.0, 6.7, 0.7, 78.9),
    Product("Овсянка", 352.0, 12.3, 6.1, 59.5),
    Product("Пшено", 348.0, 11.5, 3.3, 66.5),
    Product("Булгур", 342.0, 12.3, 1.3, 63.4),
    Product("Киноа", 368.0, 14.1, 6.1, 57.2),
    Product("Куриная грудка", 113.0, 23.6, 1.9, 0.4),
    Product("Индейка", 114.0, 24.1, 1.0, 0.0),
    Product("Говядина", 187.0, 18.9, 12.4, 0.0),
    Product("Свинина", 259.0, 16.0, 21.6, 0.0),
    Product("Лосось", 208.0, 20.0, 13.0, 0.0),
    Product("Тунец", 130.0, 29.2, 0.8, 0.0),
    Product("Треска", 82.0, 17.8, 0.7, 0.0),
    Product("Яйцо куриное", 157.0, 12.7, 11.5, 0.7),
    Product("Творог 5%", 121.0, 17.2, 5.0, 1.8),
    Product("Творог 9%", 159.0, 16.7, 9.0, 2.0),
    Product("Йогурт натуральный", 66.0, 5.0, 3.2, 3.5),
    Product("Кефир 2.5%", 53.0, 2.9, 2.5, 4.0),
    Product("Молоко 2.5%", 52.0, 2.8, 2.5, 4.7),
    Product("Сыр твёрдый", 352.0, 24.1, 29.5, 0.3),
    Product("Сметана 15%", 158.0, 2.6, 15.0, 3.0),
    Product("Фасоль", 307.0, 21.0, 2.0, 47.0),
    Product("Чечевица", 295.0, 24.0, 1.5, 46.3),
    Product("Нут", 364.0, 19.3, 6.0, 61.0),
    Product("Картофель", 80.0, 2.0, 0.4, 18.1),
    Product("Батат", 86.0, 1.6, 0.1, 20.1),
    Product("Брокколи", 34.0, 2.8, 0.4, 6.6),
    Product("Цветная капуста", 30.0, 2.5, 0.3, 5.4),
    Product("Огурец", 15.0, 0.8, 0.1, 2.8),
    Product("Помидор", 20.0, 0.9, 0.2, 3.9),
    Product("Морковь", 41.0, 0.9, 0.2, 9.6),
    Product("Свёкла", 43.0, 1.6, 0.2, 9.6),
    Product("Лук", 40.0, 1.4, 0.2, 8.2),
    Product("Капуста белокочанная", 27.0, 1.8, 0.1, 4.7),
    Product("Авокадо", 160.0, 2.0, 14.7, 8.5),
    Product("Яблоко", 47.0, 0.4, 0.4, 9.8),
    Product("Банан", 89.0, 1.5, 0.5, 21.8),
    Product("Апельсин", 43.0, 0.9, 0.2, 8.1),
    Product("Груша", 42.0, 0.4, 0.3, 10.9),
    Product("Киви", 48.0, 1.0, 0.6, 10.3),
    Product("Виноград", 65.0, 0.6, 0.2, 16.8),
    Product("Клубника", 32.0, 0.7, 0.3, 5.7),
    Product("Черника", 44.0, 1.1, 0.6, 7.6),
    Product("Миндаль", 609.0, 18.6, 53.7, 13.0),
    Product("Грецкий орех", 654.0, 15.2, 65.2, 7.0),
    Product("Семечки подсолнечника", 601.0, 20.7, 52.9, 10.5),
    Product("Оливковое масло", 898.0, 0.0, 99.8, 0.0),
    Product("Подсолнечное масло", 899.0, 0.0, 99.9, 0.0),
    Product("Хлеб ржаной", 214.0, 6.6, 1.2, 43.3),
    Product("Хлеб цельнозерновой", 247.0, 13.0, 4.2, 41.0),
    Product("Макароны", 333.0, 10.4, 1.1, 69.7),
    Product("Шоколад тёмный", 539.0, 6.2, 35.4, 48.2),
    Product("Мёд", 329.0, 0.8, 0.0, 81.5),
    Product("Сахар", 398.0, 0.0, 0.0, 99.8),
    Product("Арахисовая паста", 588.0, 25.0, 50.0, 20.0)
)
