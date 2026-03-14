import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import com.fasterxml.jackson.databind.SerializationFeature
import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import com.fasterxml.jackson.module.kotlin.readValue
import com.formdev.flatlaf.FlatDarkLaf
import com.formdev.flatlaf.FlatLightLaf
import com.formdev.flatlaf.themes.FlatMacDarkLaf
import com.formdev.flatlaf.themes.FlatMacLightLaf
import com.github.lgooddatepicker.components.DatePicker
import com.github.lgooddatepicker.components.DatePickerSettings
import java.awt.BorderLayout
import java.awt.Color
import java.awt.Dimension
import java.awt.FlowLayout
import java.awt.Font
import java.awt.Graphics
import java.awt.Graphics2D
import java.awt.GridLayout
import java.awt.RenderingHints
import java.io.File
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.Period
import java.time.format.DateTimeFormatter
import java.util.Locale
import javax.swing.BorderFactory
import javax.swing.BoxLayout
import javax.swing.DefaultComboBoxModel
import javax.swing.DefaultListCellRenderer
import javax.swing.JButton
import javax.swing.JComboBox
import javax.swing.JFrame
import javax.swing.JLabel
import javax.swing.JList
import javax.swing.JOptionPane
import javax.swing.JPanel
import javax.swing.JScrollPane
import javax.swing.JSpinner
import javax.swing.JTabbedPane
import javax.swing.JTable
import javax.swing.JTextArea
import javax.swing.JTextField
import javax.swing.ListSelectionModel
import javax.swing.SpinnerNumberModel
import javax.swing.SwingUtilities
import javax.swing.UIManager
import javax.swing.WindowConstants
import javax.swing.table.DefaultTableModel
import kotlin.math.max
import kotlin.math.abs

private val DATE_FORMAT: DateTimeFormatter = DateTimeFormatter.ofPattern("dd.MM.yyyy")
private const val STORAGE_FILE = "food-diary.json"
private const val ALL_MEAL_TYPES = "Все приёмы"
private const val ALL_PRODUCTS = "Все продукты"

fun main() {
    SwingUtilities.invokeLater {
        FoodDiaryGuiApp().show()
    }
}

class FoodDiaryGuiApp {
    private val mapper = jacksonObjectMapper()
        .findAndRegisterModules()
        .enable(SerializationFeature.INDENT_OUTPUT)

    private val state: AppState = loadState()

    private lateinit var frame: JFrame

    private val mealDatePicker = createDatePicker(LocalDate.now())
    private val mealTypeCombo = JComboBox(MealType.entries.toTypedArray())
    private val mealProductCombo = JComboBox<String>()
    private val mealFilterTypeCombo = JComboBox<String>()
    private val mealFilterProductCombo = JComboBox<String>()
    private val mealGramsSpinner = JSpinner(SpinnerNumberModel(100, 1, 5000, 10))
    private val mealTableModel = nonEditableModel("Приём", "Продукт", "Граммы", "Ккал", "Белки", "Жиры", "Углеводы")
    private val mealTable = JTable(mealTableModel)

    private val productTableModel = nonEditableModel("Название", "Ккал/100г", "Белки", "Жиры", "Углеводы")
    private val productTable = JTable(productTableModel)
    private val productNameField = JTextField()
    private val productCaloriesField = JTextField()
    private val productProteinField = JTextField()
    private val productFatField = JTextField()
    private val productCarbsField = JTextField()

    private val profileBirthDatePicker = createDatePicker(LocalDate.now().minusYears(30))
    private val profileAgeLabel = JLabel("Возраст: 30 лет")
    private val profileGenderCombo = JComboBox(Gender.entries.toTypedArray())
    private val profileWeightSpinner = JSpinner(SpinnerNumberModel(70.0, 20.0, 400.0, 0.5))
    private val profileHeightSpinner = JSpinner(SpinnerNumberModel(170.0, 100.0, 260.0, 0.5))
    private val profileActivityCombo = JComboBox(ActivityLevel.entries.toTypedArray())
    private val profileNormLabel = JLabel("Норма калорий: -")
    private val profileMacrosLabel = JLabel("Нормы БЖУ: -")

    private val reportDatePicker = createDatePicker(LocalDate.now())
    private val reportKpiCalories = JLabel("Калории: -")
    private val reportKpiProtein = JLabel("Белки: -")
    private val reportKpiFat = JLabel("Жиры: -")
    private val reportKpiCarbs = JLabel("Углеводы: -")
    private val reportStatusCalories = createStatusBadge("Калории: -")
    private val reportStatusProtein = createStatusBadge("Белки: -")
    private val reportStatusFat = createStatusBadge("Жиры: -")
    private val reportStatusCarbs = createStatusBadge("Углеводы: -")
    private val reportText = JTextArea(16, 70)

    private val weekDatePicker = createDatePicker(LocalDate.now())
    private val weekMetricCombo = JComboBox(WeekMetric.entries.toTypedArray())
    private val weekTableModel = nonEditableModel("Дата", "Ккал", "Белки", "Жиры", "Углеводы")
    private val weekTable = JTable(weekTableModel)
    private val weekSummaryLabel = JLabel("Среднее за неделю: -")
    private val weekTrendLabel = JLabel("Динамика: -")
    private var weekChartData: List<Pair<LocalDate, NutritionStats>> = emptyList()
    private val weekChartPanel = object : JPanel() {
        override fun paintComponent(g: Graphics) {
            super.paintComponent(g)
            val g2 = g as Graphics2D
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON)

            if (weekChartData.isEmpty()) {
                g2.color = if (isDarkTheme()) Color(180, 180, 180) else Color(90, 90, 90)
                g2.drawString("Недостаточно данных для графика", 16, height / 2)
                return
            }

            val left = 40
            val right = width - 20
            val top = 20
            val bottom = height - 30
            if (right <= left || bottom <= top) return

            val values = weekChartData.map { (_, stats) -> weekMetricCombo.selectedItem.let { (it as WeekMetric).extract(stats) } }
            val maxValue = max(values.maxOrNull() ?: 0.0, 1.0)

            g2.color = if (isDarkTheme()) Color(120, 120, 120) else Color(180, 180, 180)
            g2.drawLine(left, bottom, right, bottom)
            g2.drawLine(left, top, left, bottom)

            val lineColor = if (isDarkTheme()) Color(120, 190, 255) else Color(33, 150, 243)
            g2.color = lineColor
            var prevX = -1
            var prevY = -1
            val count = weekChartData.size
            weekChartData.forEachIndexed { index, (date, stats) ->
                val value = (weekMetricCombo.selectedItem as WeekMetric).extract(stats)
                val x = if (count == 1) left else left + ((right - left) * index / (count - 1))
                val y = bottom - ((bottom - top) * (value / maxValue)).toInt()

                if (prevX >= 0) g2.drawLine(prevX, prevY, x, y)
                g2.fillOval(x - 3, y - 3, 6, 6)

                g2.color = if (isDarkTheme()) Color(200, 200, 200) else Color(70, 70, 70)
                g2.drawString(date.format(DateTimeFormatter.ofPattern("dd.MM")), x - 14, bottom + 15)
                g2.color = lineColor
                prevX = x
                prevY = y
            }

            g2.color = if (isDarkTheme()) Color(200, 200, 200) else Color(70, 70, 70)
            g2.drawString("${(weekMetricCombo.selectedItem as WeekMetric).title}, max: ${maxValue.f1()}", left, top - 6)
        }
    }
    private val themeCombo = JComboBox(ThemeMode.entries.toTypedArray())

    fun show() {
        applyTheme(state.themeMode)
        frame = JFrame("Пищевой дневник")
        frame.defaultCloseOperation = WindowConstants.DO_NOTHING_ON_CLOSE
        frame.minimumSize = Dimension(1100, 760)
        frame.layout = BorderLayout()

        val tabs = JTabbedPane()
        tabs.addTab("Приёмы пищи", buildMealsPanel())
        tabs.addTab("Отчёт", buildReportPanel())
        tabs.addTab("Продукты", buildProductsPanel())
        tabs.addTab("Профиль", buildProfilePanel())
        tabs.addTab("Неделя", buildWeekPanel())

        frame.add(buildTopBar(), BorderLayout.NORTH)
        frame.add(tabs, BorderLayout.CENTER)
        frame.add(buildBottomBar(), BorderLayout.SOUTH)

        frame.addWindowListener(object : java.awt.event.WindowAdapter() {
            override fun windowClosing(e: java.awt.event.WindowEvent) {
                saveState()
                frame.dispose()
            }
        })

        loadProfileToForm()
        refreshAllViews()
        setupVisuals()

        frame.setLocationRelativeTo(null)
        frame.isVisible = true
    }

    private fun buildTopBar(): JPanel {
        val panel = JPanel(BorderLayout())
        panel.border = BorderFactory.createEmptyBorder(8, 10, 4, 10)

        val title = JLabel("Пищевой дневник")
        title.font = title.font.deriveFont(Font.BOLD, 16f)
        panel.add(title, BorderLayout.WEST)

        val right = JPanel(FlowLayout(FlowLayout.RIGHT, 8, 0))
        right.add(JLabel("Тема"))
        themeCombo.selectedItem = state.themeMode
        themeCombo.addActionListener {
            val selected = themeCombo.selectedItem as? ThemeMode ?: return@addActionListener
            if (state.themeMode == selected) return@addActionListener
            state.themeMode = selected
            applyTheme(selected)
            SwingUtilities.updateComponentTreeUI(frame)
            frame.repaint()
        }
        right.add(themeCombo)
        panel.add(right, BorderLayout.EAST)

        return panel
    }

    private fun buildMealsPanel(): JPanel {
        val panel = JPanel(BorderLayout(10, 10))
        panel.border = BorderFactory.createEmptyBorder(10, 10, 10, 10)

        val form = JPanel(GridLayout(2, 5, 8, 8))
        form.add(JLabel("Дата"))
        form.add(JLabel("Приём"))
        form.add(JLabel("Продукт"))
        form.add(JLabel("Граммы"))
        form.add(JLabel(" "))

        form.add(mealDatePicker)
        form.add(mealTypeCombo)
        form.add(mealProductCombo)
        form.add(mealGramsSpinner)

        val addButton = JButton("Добавить")
        addButton.addActionListener {
            addMealItem()
        }
        form.add(addButton)

        val refreshButton = JButton("Обновить таблицу")
        refreshButton.addActionListener { refreshMealsTable() }

        val filters = JPanel(FlowLayout(FlowLayout.LEFT, 8, 0))
        filters.add(JLabel("Фильтр приёма:"))
        filters.add(mealFilterTypeCombo)
        filters.add(JLabel("Фильтр продукта:"))
        filters.add(mealFilterProductCombo)
        val clearFilters = JButton("Сбросить фильтры")
        clearFilters.addActionListener {
            mealFilterTypeCombo.selectedItem = ALL_MEAL_TYPES
            mealFilterProductCombo.selectedItem = ALL_PRODUCTS
            refreshMealsTable()
        }
        filters.add(clearFilters)

        mealDatePicker.addDateChangeListener { refreshMealsTable() }
        mealFilterTypeCombo.addActionListener { refreshMealsTable() }
        mealFilterProductCombo.addActionListener { refreshMealsTable() }

        val top = JPanel(BorderLayout())
        top.add(form, BorderLayout.CENTER)
        top.add(refreshButton, BorderLayout.EAST)
        top.add(filters, BorderLayout.SOUTH)

        mealTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION)
        panel.add(top, BorderLayout.NORTH)
        panel.add(JScrollPane(mealTable), BorderLayout.CENTER)

        return panel
    }

    private fun buildReportPanel(): JPanel {
        val panel = JPanel(BorderLayout(10, 10))
        panel.border = BorderFactory.createEmptyBorder(10, 10, 10, 10)

        val controls = JPanel(FlowLayout(FlowLayout.LEFT, 8, 0))
        controls.add(JLabel("Дата отчёта:"))
        controls.add(reportDatePicker)

        val generateButton = JButton("Сформировать")
        generateButton.addActionListener { generateDayReport() }
        controls.add(generateButton)

        val kpiPanel = JPanel(GridLayout(1, 4, 8, 8))
        kpiPanel.border = BorderFactory.createTitledBorder("KPI за день")
        kpiPanel.add(wrapMetricLabel(reportKpiCalories))
        kpiPanel.add(wrapMetricLabel(reportKpiProtein))
        kpiPanel.add(wrapMetricLabel(reportKpiFat))
        kpiPanel.add(wrapMetricLabel(reportKpiCarbs))

        val statusPanel = JPanel(GridLayout(1, 4, 8, 8))
        statusPanel.border = BorderFactory.createTitledBorder("Статус норм")
        statusPanel.add(reportStatusCalories)
        statusPanel.add(reportStatusProtein)
        statusPanel.add(reportStatusFat)
        statusPanel.add(reportStatusCarbs)

        val top = JPanel(BorderLayout(0, 8))
        top.add(controls, BorderLayout.NORTH)
        top.add(kpiPanel, BorderLayout.CENTER)
        top.add(statusPanel, BorderLayout.SOUTH)

        reportText.isEditable = false
        reportText.lineWrap = true
        reportText.wrapStyleWord = true

        panel.add(top, BorderLayout.NORTH)
        panel.add(JScrollPane(reportText), BorderLayout.CENTER)
        return panel
    }

    private fun buildProductsPanel(): JPanel {
        val panel = JPanel(BorderLayout(10, 10))
        panel.border = BorderFactory.createEmptyBorder(10, 10, 10, 10)

        productTable.selectionModel.addListSelectionListener {
            if (!it.valueIsAdjusting) fillProductFormFromSelection()
        }

        val form = JPanel(GridLayout(2, 5, 8, 8))
        form.add(JLabel("Название"))
        form.add(JLabel("Ккал/100г"))
        form.add(JLabel("Белки"))
        form.add(JLabel("Жиры"))
        form.add(JLabel("Углеводы"))

        form.add(productNameField)
        form.add(productCaloriesField)
        form.add(productProteinField)
        form.add(productFatField)
        form.add(productCarbsField)

        val buttons = JPanel()
        val addButton = JButton("Добавить")
        addButton.addActionListener { addProduct() }
        val updateButton = JButton("Обновить")
        updateButton.addActionListener { updateProduct() }
        val deleteButton = JButton("Удалить")
        deleteButton.addActionListener { deleteProduct() }

        buttons.add(addButton)
        buttons.add(updateButton)
        buttons.add(deleteButton)

        val top = JPanel(BorderLayout())
        top.add(form, BorderLayout.CENTER)
        top.add(buttons, BorderLayout.SOUTH)

        panel.add(top, BorderLayout.NORTH)
        panel.add(JScrollPane(productTable), BorderLayout.CENTER)
        return panel
    }

    private fun buildProfilePanel(): JPanel {
        val panel = JPanel(BorderLayout(10, 10))
        panel.border = BorderFactory.createEmptyBorder(10, 10, 10, 10)

        val form = JPanel(GridLayout(6, 2, 8, 8))
        form.add(JLabel("Дата рождения"))
        form.add(profileBirthDatePicker)

        form.add(JLabel("Возраст"))
        form.add(profileAgeLabel)

        form.add(JLabel("Пол"))
        form.add(profileGenderCombo)

        form.add(JLabel("Вес (кг)"))
        form.add(profileWeightSpinner)

        form.add(JLabel("Рост (см)"))
        form.add(profileHeightSpinner)

        form.add(JLabel("Активность"))
        form.add(profileActivityCombo)

        profileBirthDatePicker.addDateChangeListener { updateAgePreview() }

        val saveButton = JButton("Сохранить профиль")
        saveButton.addActionListener { saveProfileFromForm() }

        val infoBox = JPanel()
        infoBox.layout = BoxLayout(infoBox, BoxLayout.Y_AXIS)
        infoBox.border = BorderFactory.createTitledBorder("Нормы")
        infoBox.add(profileNormLabel)
        infoBox.add(profileMacrosLabel)

        panel.add(form, BorderLayout.NORTH)
        panel.add(infoBox, BorderLayout.CENTER)
        panel.add(saveButton, BorderLayout.SOUTH)

        return panel
    }

    private fun buildWeekPanel(): JPanel {
        val panel = JPanel(BorderLayout(10, 10))
        panel.border = BorderFactory.createEmptyBorder(10, 10, 10, 10)

        val top = JPanel()
        top.add(JLabel("Дата недели:"))
        top.add(weekDatePicker)
        top.add(JLabel("График:"))
        top.add(weekMetricCombo)
        val refreshButton = JButton("Сформировать")
        refreshButton.addActionListener { refreshWeekReport() }
        top.add(refreshButton)
        weekMetricCombo.addActionListener { weekChartPanel.repaint() }

        val summary = JPanel(GridLayout(2, 1))
        summary.border = BorderFactory.createTitledBorder("Итоги")
        summary.add(weekSummaryLabel)
        summary.add(weekTrendLabel)

        weekChartPanel.border = BorderFactory.createTitledBorder("Динамика")
        weekChartPanel.preferredSize = Dimension(360, 220)

        val bottom = JPanel(BorderLayout(8, 8))
        bottom.add(summary, BorderLayout.NORTH)
        bottom.add(weekChartPanel, BorderLayout.CENTER)

        panel.add(top, BorderLayout.NORTH)
        panel.add(JScrollPane(weekTable), BorderLayout.CENTER)
        panel.add(bottom, BorderLayout.SOUTH)
        return panel
    }

    private fun buildBottomBar(): JPanel {
        val panel = JPanel(FlowLayout(FlowLayout.RIGHT, 10, 8))
        val saveButton = JButton("Сохранить")
        saveButton.addActionListener {
            saveState()
            info("Данные сохранены")
        }
        val exitButton = JButton("Сохранить и выйти")
        exitButton.addActionListener {
            saveState()
            frame.dispose()
        }

        panel.add(saveButton)
        panel.add(exitButton)
        return panel
    }

    private fun setupVisuals() {
        listOf(mealTable, productTable, weekTable).forEach { table ->
            table.rowHeight = 26
            table.fillsViewportHeight = true
            table.autoCreateRowSorter = true
        }
        applyComboBoxRenderers()
        reportText.font = Font(Font.MONOSPACED, Font.PLAIN, 13)
    }

    private fun applyComboBoxRenderers() {
        val renderer = createReadableComboBoxRenderer()
        listOf<JComboBox<*>>(
            mealTypeCombo,
            mealProductCombo,
            mealFilterTypeCombo,
            mealFilterProductCombo,
            profileGenderCombo,
            profileActivityCombo,
            weekMetricCombo,
            themeCombo
        ).forEach { comboBox ->
            comboBox.renderer = renderer
        }
    }

    private fun createReadableComboBoxRenderer(): DefaultListCellRenderer {
        val fallbackBackground = Color.WHITE
        val fallbackForeground = Color(25, 25, 25)
        val fallbackSelectionBackground = Color(33, 150, 243)
        val fallbackSelectionForeground = Color.WHITE

        return object : DefaultListCellRenderer() {
            override fun getListCellRendererComponent(
                list: JList<*>?,
                value: Any?,
                index: Int,
                isSelected: Boolean,
                cellHasFocus: Boolean
            ) = super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus).also { component ->
                val baseBackground = list?.background
                    ?: UIManager.getColor("ComboBox.background")
                    ?: UIManager.getColor("List.background")
                    ?: fallbackBackground
                val baseForeground = list?.foreground
                    ?: UIManager.getColor("ComboBox.foreground")
                    ?: UIManager.getColor("List.foreground")
                    ?: fallbackForeground
                val selectionBackground = list?.selectionBackground
                    ?: UIManager.getColor("ComboBox.selectionBackground")
                    ?: UIManager.getColor("List.selectionBackground")
                    ?: fallbackSelectionBackground
                val selectionForeground = list?.selectionForeground
                    ?: UIManager.getColor("ComboBox.selectionForeground")
                    ?: UIManager.getColor("List.selectionForeground")
                    ?: fallbackSelectionForeground

                if (isSelected && index >= 0) {
                    component.background = selectionBackground
                    component.foreground = selectionForeground
                } else {
                    component.background = baseBackground
                    component.foreground = baseForeground
                }
            }
        }
    }

    private fun refreshAllViews() {
        refreshProductTable()
        refreshProductCombo()
        refreshMealTypeFilter()
        refreshMealsTable()
        generateDayReport()
        refreshWeekReport()
        updateProfileNorms()
    }

    private fun addMealItem() {
        val date = mealDatePicker.date
        if (date == null) {
            error("Выберите дату")
            return
        }
        val mealType = mealTypeCombo.selectedItem as MealType
        val productName = mealProductCombo.selectedItem as? String
        if (productName.isNullOrBlank()) {
            error("Выберите продукт")
            return
        }
        val grams = (mealGramsSpinner.value as Number).toInt()

        val daily = state.records.getOrPut(date) { DailyRecord(date = date, meals = mutableListOf()) }
        val meal = daily.meals.firstOrNull { it.type == mealType }
        if (meal == null) {
            daily.meals += Meal(type = mealType, items = mutableListOf(MealItem(productName, grams)))
        } else {
            meal.items += MealItem(productName, grams)
        }

        refreshMealsTable()
        generateDayReport()
        refreshWeekReport()
    }

    private fun refreshMealsTable() {
        mealTableModel.setRowCount(0)
        val date = mealDatePicker.date ?: return
        val daily = state.records[date] ?: return
        val typeFilter = mealFilterTypeCombo.selectedItem?.toString() ?: ALL_MEAL_TYPES
        val productFilter = mealFilterProductCombo.selectedItem?.toString() ?: ALL_PRODUCTS

        for (meal in daily.meals.sortedBy { it.type.order }) {
            if (typeFilter != ALL_MEAL_TYPES && meal.type.title != typeFilter) continue
            for (item in meal.items) {
                if (productFilter != ALL_PRODUCTS && item.productName != productFilter) continue
                val product = findProductByName(item.productName)
                if (product != null) {
                    val s = NutritionCalculator.itemStats(product, item.quantity)
                    mealTableModel.addRow(
                        arrayOf(
                            meal.type.title,
                            item.productName,
                            item.quantity,
                            s.totalCalories.f1(),
                            s.totalProtein.f1(),
                            s.totalFat.f1(),
                            s.totalCarbs.f1()
                        )
                    )
                }
            }
        }
    }

    private fun generateDayReport() {
        val date = reportDatePicker.date ?: run {
            reportText.text = "Выберите корректную дату отчёта"
            updateReportDashboard(null, null, null, null, null)
            return
        }

        val daily = state.records[date]
        if (daily == null || daily.meals.isEmpty()) {
            reportText.text = "Записей за ${date.format(DATE_FORMAT)} нет"
            updateReportDashboard(null, null, null, null, null)
            return
        }

        val total = NutritionCalculator.dailyStats(daily, state.products)
        val targets = state.profile?.let { NutritionCalculator.targets(it) }
        val caloriesStatus = targets?.let { statusBySingleTarget(total.totalCalories, it.calories, 0.10, 0.20) }
        val proteinStatus = targets?.let { statusByRange(total.totalProtein, it.protein) }
        val fatStatus = targets?.let { statusByRange(total.totalFat, it.fat) }
        val carbsStatus = targets?.let { statusByRange(total.totalCarbs, it.carbs) }
        updateReportDashboard(total, caloriesStatus, proteinStatus, fatStatus, carbsStatus)

        val report = buildString {
            appendLine("Отчёт за ${date.format(DATE_FORMAT)}")
            appendLine()
            daily.meals.sortedBy { it.type.order }.forEach { meal ->
                appendLine("${meal.type.title}:")
                meal.items.forEach { item ->
                    val product = findProductByName(item.productName)
                    if (product != null) {
                        val s = NutritionCalculator.itemStats(product, item.quantity)
                        appendLine(
                            "- ${item.productName} (${item.quantity}г): ${s.totalCalories.f1()} ккал, " +
                                "Б:${s.totalProtein.f1()} Ж:${s.totalFat.f1()} У:${s.totalCarbs.f1()}"
                        )
                    }
                }
                appendLine()
            }

            appendLine("Итого:")
            appendLine("Калории: ${total.totalCalories.f1()} ккал")
            appendLine("Белки: ${total.totalProtein.f1()} г")
            appendLine("Жиры: ${total.totalFat.f1()} г")
            appendLine("Углеводы: ${total.totalCarbs.f1()} г")

            state.profile?.let { _ ->
                val profileTargets = targets ?: return@let
                appendLine()
                appendLine("Норма калорий: ${profileTargets.calories.f1()} ккал")
                appendLine("Норма белков: ${profileTargets.protein.min.f1()}-${profileTargets.protein.max.f1()} г")
                appendLine("Норма жиров: ${profileTargets.fat.min.f1()}-${profileTargets.fat.max.f1()} г")
                appendLine("Норма углеводов: ${profileTargets.carbs.min.f1()}-${profileTargets.carbs.max.f1()} г")

                appendLine()
                appendLine("Статус:")
                appendLine("- Калории: ${caloriesStatus?.text ?: "-"}")
                appendLine("- Белки: ${proteinStatus?.text ?: "-"}")
                appendLine("- Жиры: ${fatStatus?.text ?: "-"}")
                appendLine("- Углеводы: ${carbsStatus?.text ?: "-"}")

                val recs = NutritionCalculator.recommendations(total, profileTargets)
                if (recs.isNotEmpty()) {
                    appendLine()
                    appendLine("Рекомендации:")
                    recs.forEach { appendLine("- $it") }
                }
            }
        }

        reportText.text = report
        reportText.caretPosition = 0
    }

    private fun refreshProductTable() {
        productTableModel.setRowCount(0)
        state.products.sortedBy { it.name.lowercase() }.forEach { p ->
            productTableModel.addRow(arrayOf(p.name, p.calories.f1(), p.protein.f1(), p.fat.f1(), p.carbs.f1()))
        }
    }

    private fun refreshProductCombo() {
        val model = DefaultComboBoxModel<String>()
        state.products.sortedBy { it.name.lowercase() }.forEach { model.addElement(it.name) }
        mealProductCombo.model = model

        val filterModel = DefaultComboBoxModel<String>()
        filterModel.addElement(ALL_PRODUCTS)
        state.products.sortedBy { it.name.lowercase() }.forEach { filterModel.addElement(it.name) }
        val current = mealFilterProductCombo.selectedItem?.toString() ?: ALL_PRODUCTS
        mealFilterProductCombo.model = filterModel
        mealFilterProductCombo.selectedItem = if ((0 until filterModel.size).any { filterModel.getElementAt(it) == current }) {
            current
        } else {
            ALL_PRODUCTS
        }
    }

    private fun refreshMealTypeFilter() {
        val model = DefaultComboBoxModel<String>()
        model.addElement(ALL_MEAL_TYPES)
        MealType.entries.forEach { model.addElement(it.title) }
        val current = mealFilterTypeCombo.selectedItem?.toString() ?: ALL_MEAL_TYPES
        mealFilterTypeCombo.model = model
        mealFilterTypeCombo.selectedItem = if ((0 until model.size).any { model.getElementAt(it) == current }) current else ALL_MEAL_TYPES
    }

    private fun fillProductFormFromSelection() {
        val row = productTable.selectedRow
        if (row < 0) return
        productNameField.text = productTableModel.getValueAt(row, 0).toString()
        productCaloriesField.text = productTableModel.getValueAt(row, 1).toString()
        productProteinField.text = productTableModel.getValueAt(row, 2).toString()
        productFatField.text = productTableModel.getValueAt(row, 3).toString()
        productCarbsField.text = productTableModel.getValueAt(row, 4).toString()
    }

    private fun addProduct() {
        val name = productNameField.text.trim()
        if (name.isBlank()) {
            error("Название не может быть пустым")
            return
        }
        if (findProductByName(name) != null) {
            error("Продукт с таким названием уже существует")
            return
        }

        val calories = parseDoubleField(productCaloriesField.text, "Калории", 0.0, 1500.0) ?: return
        val protein = parseDoubleField(productProteinField.text, "Белки", 0.0, 100.0) ?: return
        val fat = parseDoubleField(productFatField.text, "Жиры", 0.0, 100.0) ?: return
        val carbs = parseDoubleField(productCarbsField.text, "Углеводы", 0.0, 100.0) ?: return

        state.products += Product(name, calories, protein, fat, carbs)
        refreshProductTable()
        refreshProductCombo()
        refreshMealsTable()
        generateDayReport()
        refreshWeekReport()
    }

    private fun updateProduct() {
        val row = productTable.selectedRow
        if (row < 0) {
            error("Выберите продукт в таблице")
            return
        }
        val selectedName = productTableModel.getValueAt(row, 0).toString()
        val product = findProductByName(selectedName) ?: return

        val newName = productNameField.text.trim()
        if (newName.isBlank()) {
            error("Название не может быть пустым")
            return
        }

        val duplicate = state.products.firstOrNull { it !== product && it.name.equals(newName, ignoreCase = true) }
        if (duplicate != null) {
            error("Продукт с таким названием уже существует")
            return
        }

        val calories = parseDoubleField(productCaloriesField.text, "Калории", 0.0, 1500.0) ?: return
        val protein = parseDoubleField(productProteinField.text, "Белки", 0.0, 100.0) ?: return
        val fat = parseDoubleField(productFatField.text, "Жиры", 0.0, 100.0) ?: return
        val carbs = parseDoubleField(productCarbsField.text, "Углеводы", 0.0, 100.0) ?: return

        val oldName = product.name
        product.name = newName
        product.calories = calories
        product.protein = protein
        product.fat = fat
        product.carbs = carbs

        if (!oldName.equals(newName, ignoreCase = true)) {
            state.records.values.forEach { d ->
                d.meals.forEach { m ->
                    m.items.filter { it.productName.equals(oldName, ignoreCase = true) }
                        .forEach { it.productName = newName }
                }
            }
        }

        refreshProductTable()
        refreshProductCombo()
        refreshMealsTable()
        generateDayReport()
        refreshWeekReport()
    }

    private fun deleteProduct() {
        val row = productTable.selectedRow
        if (row < 0) {
            error("Выберите продукт в таблице")
            return
        }

        val name = productTableModel.getValueAt(row, 0).toString()
        val product = findProductByName(name) ?: return

        val inUse = state.records.values.any { d ->
            d.meals.any { m -> m.items.any { it.productName.equals(product.name, ignoreCase = true) } }
        }
        if (inUse) {
            error("Удаление запрещено: продукт используется в записях")
            return
        }

        val confirm = JOptionPane.showConfirmDialog(frame, "Удалить продукт '$name'?", "Подтверждение", JOptionPane.YES_NO_OPTION)
        if (confirm != JOptionPane.YES_OPTION) return

        state.products.remove(product)
        refreshProductTable()
        refreshProductCombo()
        refreshMealsTable()
        generateDayReport()
        refreshWeekReport()
    }

    private fun loadProfileToForm() {
        val p = state.profile ?: return
        val birthDate = p.birthDate ?: p.age?.let { LocalDate.now().minusYears(it.toLong()) }
        if (birthDate != null) {
            profileBirthDatePicker.date = birthDate
        }
        profileGenderCombo.selectedItem = p.gender
        profileWeightSpinner.value = p.weight
        profileHeightSpinner.value = p.height
        profileActivityCombo.selectedItem = p.activityLevel
        updateAgePreview()
    }

    private fun saveProfileFromForm() {
        val birthDate = profileBirthDatePicker.date
        if (birthDate == null) {
            error("Выберите дату рождения")
            return
        }
        val age = calculateAgeYears(birthDate)
        if (age < 0) {
            error("Дата рождения не может быть в будущем")
            return
        }
        val profile = UserProfile(
            birthDate = birthDate,
            age = null,
            gender = profileGenderCombo.selectedItem as Gender,
            weight = (profileWeightSpinner.value as Number).toDouble(),
            height = (profileHeightSpinner.value as Number).toDouble(),
            activityLevel = profileActivityCombo.selectedItem as ActivityLevel
        )
        state.profile = profile
        updateProfileNorms()
        generateDayReport()
        refreshWeekReport()
        info("Профиль сохранён")
    }

    private fun updateProfileNorms() {
        val profile = state.profile
        if (profile == null) {
            profileAgeLabel.text = "Возраст: -"
            profileNormLabel.text = "Норма калорий: -"
            profileMacrosLabel.text = "Нормы БЖУ: -"
            return
        }

        profileAgeLabel.text = "Возраст: ${profile.actualAge()} лет"
        val t = NutritionCalculator.targets(profile)
        profileNormLabel.text = "Норма калорий: ${t.calories.f1()} ккал/сутки"
        profileMacrosLabel.text =
            "Б: ${t.protein.min.f1()}-${t.protein.max.f1()} г, " +
                "Ж: ${t.fat.min.f1()}-${t.fat.max.f1()} г, " +
                "У: ${t.carbs.min.f1()}-${t.carbs.max.f1()} г"
    }

    private fun refreshWeekReport() {
        weekTableModel.setRowCount(0)
        val referenceDate = weekDatePicker.date ?: return
        val weekStart = referenceDate.with(DayOfWeek.MONDAY)
        val weekDates = (0..6).map { weekStart.plusDays(it.toLong()) }
        val records = weekDates.mapNotNull { state.records[it] }.sortedBy { it.date }
        weekChartData = records.map { it.date to NutritionCalculator.dailyStats(it, state.products) }

        records.forEach { daily ->
            val s = NutritionCalculator.dailyStats(daily, state.products)
            weekTableModel.addRow(
                arrayOf(
                    daily.date.format(DATE_FORMAT),
                    s.totalCalories.f1(),
                    s.totalProtein.f1(),
                    s.totalFat.f1(),
                    s.totalCarbs.f1()
                )
            )
        }

        val w = NutritionCalculator.weeklyStats(records, state.products)
        weekSummaryLabel.text =
            "Среднее за неделю: ${w.average.totalCalories.f1()} ккал, " +
                "Б ${w.average.totalProtein.f1()} / Ж ${w.average.totalFat.f1()} / У ${w.average.totalCarbs.f1()}"
        weekTrendLabel.text = "Динамика: ${w.trend}"
        weekChartPanel.repaint()
    }

    private fun loadState(): AppState {
        val file = File(STORAGE_FILE)
        if (!file.exists()) {
            return AppState(products = defaultProducts().toMutableList())
        }

        return try {
            val loaded: AppState = mapper.readValue(file)
            val products = if (loaded.products.isEmpty()) defaultProducts().toMutableList() else loaded.products
            loaded.copy(products = products)
        } catch (e: Exception) {
            AppState(products = defaultProducts().toMutableList())
        }
    }

    private fun saveState() {
        mapper.writeValue(File(STORAGE_FILE), state)
    }

    private fun findProductByName(name: String): Product? =
        state.products.firstOrNull { it.name.equals(name.trim(), ignoreCase = true) }

    private fun parseDoubleField(value: String, title: String, min: Double, max: Double): Double? {
        val parsed = value.trim().replace(',', '.').toDoubleOrNull()
        if (parsed == null || parsed !in min..max) {
            error("$title: введите число от ${min.f1()} до ${max.f1()}")
            return null
        }
        return parsed
    }

    private fun updateAgePreview() {
        val birthDate = profileBirthDatePicker.date
        if (birthDate == null) {
            profileAgeLabel.text = "Возраст: -"
            return
        }
        val age = calculateAgeYears(birthDate)
        profileAgeLabel.text = if (age >= 0) "Возраст: $age лет" else "Возраст: некорректная дата"
    }

    private fun calculateAgeYears(birthDate: LocalDate, on: LocalDate = LocalDate.now()): Int {
        if (birthDate.isAfter(on)) return -1
        return Period.between(birthDate, on).years
    }

    private fun createDatePicker(initialDate: LocalDate): DatePicker {
        val ruLocale = Locale.Builder().setLanguage("ru").setRegion("RU").build()
        val settings = DatePickerSettings(ruLocale)
        settings.formatForDatesCommonEra = DATE_FORMAT
        val picker = DatePicker(settings)
        picker.date = initialDate
        return picker
    }

    private fun wrapMetricLabel(label: JLabel): JPanel {
        val panel = JPanel(FlowLayout(FlowLayout.LEFT, 6, 6))
        panel.border = BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Color(180, 180, 180)),
            BorderFactory.createEmptyBorder(2, 4, 2, 4)
        )
        panel.add(label)
        return panel
    }

    private fun createStatusBadge(text: String): JLabel {
        val label = JLabel(text)
        label.isOpaque = true
        label.border = BorderFactory.createEmptyBorder(6, 8, 6, 8)
        label.background = Color(210, 210, 210)
        return label
    }

    private fun updateReportDashboard(
        total: NutritionStats?,
        caloriesStatus: MetricStatus?,
        proteinStatus: MetricStatus?,
        fatStatus: MetricStatus?,
        carbsStatus: MetricStatus?
    ) {
        if (total == null) {
            reportKpiCalories.text = "Калории: -"
            reportKpiProtein.text = "Белки: -"
            reportKpiFat.text = "Жиры: -"
            reportKpiCarbs.text = "Углеводы: -"
        } else {
            reportKpiCalories.text = "Калории: ${total.totalCalories.f1()} ккал"
            reportKpiProtein.text = "Белки: ${total.totalProtein.f1()} г"
            reportKpiFat.text = "Жиры: ${total.totalFat.f1()} г"
            reportKpiCarbs.text = "Углеводы: ${total.totalCarbs.f1()} г"
        }

        applyStatusBadge(reportStatusCalories, "Калории", caloriesStatus)
        applyStatusBadge(reportStatusProtein, "Белки", proteinStatus)
        applyStatusBadge(reportStatusFat, "Жиры", fatStatus)
        applyStatusBadge(reportStatusCarbs, "Углеводы", carbsStatus)
    }

    private fun applyStatusBadge(label: JLabel, metricName: String, status: MetricStatus?) {
        if (status == null) {
            label.text = "$metricName: нет профиля"
            label.background = Color(170, 170, 170)
            label.foreground = Color(20, 20, 20)
            return
        }
        label.text = "$metricName: ${status.text}"
        when (status.text) {
            "в норме" -> {
                label.background = Color(76, 175, 80)
                label.foreground = Color.WHITE
            }
            "умеренное отклонение" -> {
                label.background = Color(255, 193, 7)
                label.foreground = Color(25, 25, 25)
            }
            else -> {
                label.background = Color(244, 67, 54)
                label.foreground = Color.WHITE
            }
        }
    }

    private fun info(message: String) {
        JOptionPane.showMessageDialog(frame, message, "Пищевой дневник", JOptionPane.INFORMATION_MESSAGE)
    }

    private fun error(message: String) {
        JOptionPane.showMessageDialog(frame, message, "Ошибка", JOptionPane.ERROR_MESSAGE)
    }

    private fun applyTheme(mode: ThemeMode) {
        try {
            when (mode) {
                ThemeMode.SYSTEM -> applySystemTheme()
                ThemeMode.LIGHT -> FlatLightLaf.setup()
                ThemeMode.DARK -> FlatDarkLaf.setup()
            }
        } catch (_: Exception) {
            UIManager.getCrossPlatformLookAndFeelClassName().let { UIManager.setLookAndFeel(it) }
        }
    }

    private fun applySystemTheme() {
        if (isMac()) {
            if (isMacDarkMode()) FlatMacDarkLaf.setup() else FlatMacLightLaf.setup()
        } else {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName())
        }
    }

    private fun isMac(): Boolean = System.getProperty("os.name").contains("Mac", ignoreCase = true)

    private fun isMacDarkMode(): Boolean {
        return try {
            val desktopProp = java.awt.Toolkit.getDefaultToolkit()
                .getDesktopProperty("apple.awt.application.appearance")?.toString()
            if (desktopProp != null && desktopProp.contains("dark", ignoreCase = true)) {
                true
            } else {
                val process = ProcessBuilder("defaults", "read", "-g", "AppleInterfaceStyle").start()
                val output = process.inputStream.bufferedReader().readText().trim()
                process.waitFor()
                output.equals("Dark", ignoreCase = true)
            }
        } catch (_: Exception) {
            false
        }
    }

    private fun isDarkTheme(): Boolean {
        val bg = UIManager.getColor("Panel.background") ?: return false
        val luminance = (0.2126 * bg.red + 0.7152 * bg.green + 0.0722 * bg.blue)
        return luminance < 130
    }

    private fun nonEditableModel(vararg headers: String): DefaultTableModel {
        return object : DefaultTableModel(headers, 0) {
            override fun isCellEditable(row: Int, column: Int): Boolean = false
        }
    }

    private fun statusBySingleTarget(value: Double, target: Double, warnRatio: Double, criticalRatio: Double): MetricStatus {
        val diff = if (target == 0.0) 0.0 else (value - target) / target
        return when {
            abs(diff) <= warnRatio -> MetricStatus("в норме")
            abs(diff) <= criticalRatio -> MetricStatus("умеренное отклонение")
            else -> MetricStatus("критическое отклонение")
        }
    }

    private fun statusByRange(value: Double, range: TargetRange): MetricStatus {
        if (value in range.min..range.max) return MetricStatus("в норме")

        val nearLower = value < range.min && value >= range.min * 0.8
        val nearUpper = value > range.max && value <= range.max * 1.2
        return if (nearLower || nearUpper) {
            MetricStatus("умеренное отклонение")
        } else {
            MetricStatus("критическое отклонение")
        }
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
        val age = profile.actualAge()
        val base = when (profile.gender) {
            Gender.МУЖСКОЙ -> 10 * profile.weight + 6.25 * profile.height - 5 * age + 5
            Gender.ЖЕНСКИЙ -> 10 * profile.weight + 6.25 * profile.height - 5 * age - 161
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
    var profile: UserProfile? = null,
    var themeMode: ThemeMode = ThemeMode.SYSTEM
)

data class Product(
    var name: String,
    var calories: Double,
    var protein: Double,
    var fat: Double,
    var carbs: Double
) {
    override fun toString(): String = name
}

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
    val birthDate: LocalDate? = null,
    val age: Int? = null,
    val gender: Gender,
    val weight: Double,
    val height: Double,
    val activityLevel: ActivityLevel
) {
    fun actualAge(onDate: LocalDate = LocalDate.now()): Int {
        val calculated = when {
            birthDate != null && !birthDate.isAfter(onDate) -> Period.between(birthDate, onDate).years
            age != null -> age
            else -> 30
        }
        return calculated.coerceIn(0, 120)
    }
}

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
    val text: String
)

enum class MealType(val title: String, val order: Int) {
    ЗАВТРАК("Завтрак", 1),
    ОБЕД("Обед", 2),
    УЖИН("Ужин", 3),
    ПЕРЕКУС("Перекус", 4);

    override fun toString(): String = title
}

enum class Gender(val title: String) {
    МУЖСКОЙ("Мужской"),
    ЖЕНСКИЙ("Женский");

    override fun toString(): String = title
}

enum class ActivityLevel(val title: String, val coefficient: Double) {
    НИЗКАЯ("Низкая", 1.2),
    СРЕДНЯЯ("Средняя", 1.55),
    ВЫСОКАЯ("Высокая", 1.9);

    override fun toString(): String = "$title (${coefficient})"
}

enum class ThemeMode(private val title: String) {
    SYSTEM("Системная"),
    LIGHT("Светлая"),
    DARK("Тёмная");

    override fun toString(): String = title
}

enum class WeekMetric(val title: String, val extract: (NutritionStats) -> Double) {
    CALORIES("Калории", { it.totalCalories }),
    PROTEIN("Белки", { it.totalProtein }),
    FAT("Жиры", { it.totalFat }),
    CARBS("Углеводы", { it.totalCarbs });

    override fun toString(): String = title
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
