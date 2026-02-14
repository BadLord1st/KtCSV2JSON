import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import com.fasterxml.jackson.databind.SerializationFeature
import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import com.fasterxml.jackson.module.kotlin.readValue
import java.io.File
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import kotlin.math.abs

private val DATE_FORMAT: DateTimeFormatter = DateTimeFormatter.ofPattern("dd.MM.yyyy")
private const val STORAGE_FILE = "food-diary.json"
private const val PAGE_SIZE = 3

fun main() {
    FoodDiaryApp().run()
}

class FoodDiaryApp {
    private val mapper = jacksonObjectMapper()
        .findAndRegisterModules()
        .enable(SerializationFeature.INDENT_OUTPUT)

    private val state: AppState = loadState()

    fun run() {
        println("Пищевой дневник")
        try {
            loop@ while (true) {
                println()
                println("1. Ввести приём пищи")
                println("2. Просмотреть отчёт за день")
                println("3. Управление продуктами")
                println("4. Настроить профиль")
                println("5. История и отчёт за неделю")
                println("6. Сохранить и выйти")

                when (readInt("Выберите действие: ", 1, 6)) {
                    1 -> inputMeal()
                    2 -> printDailyReport()
                    3 -> manageProducts()
                    4 -> setupProfile()
                    5 -> printWeeklyHistoryAndStats()
                    6 -> {
                        saveState()
                        println("Данные сохранены. До свидания!")
                        break@loop
                    }
                }
            }
        } catch (_: EndOfInputException) {
            saveState()
            println()
            println("Ввод завершён. Данные сохранены.")
        }
    }

    private fun inputMeal() {
        val date = readDate("Введите дату (дд.мм.гггг) или Enter для сегодня: ", allowEmpty = true) ?: LocalDate.now()
        val mealType = readMealType()

        val mealItems = mutableListOf<MealItem>()
        while (true) {
            println()
            println("Добавление продукта (доступно ${state.products.size}):")
            val productName = readProductNameOrList()
            val product = findProductByName(productName)
            if (product == null) {
                println("Продукт не найден. Попробуйте ещё раз.")
                continue
            }
            val grams = readInt("Количество (г): ", 1, 5000)
            mealItems += MealItem(productName = product.name, quantity = grams)

            val more = readChoice("Добавить ещё продукт в этот приём пищи? (д/н): ", listOf("д", "н"))
            if (more == "н") break
        }

        if (mealItems.isEmpty()) {
            println("Приём пищи не добавлен: список продуктов пуст.")
            return
        }

        val daily = state.records.getOrPut(date) { DailyRecord(date = date, meals = mutableListOf()) }
        val existing = daily.meals.firstOrNull { it.type == mealType }
        if (existing == null) {
            daily.meals += Meal(type = mealType, items = mealItems)
        } else {
            existing.items += mealItems
        }

        println("Приём пищи сохранён: ${mealType.title} за ${date.format(DATE_FORMAT)}.")
    }

    private fun printDailyReport() {
        val date = readDate("Введите дату отчёта (дд.мм.гггг) или Enter для сегодня: ", allowEmpty = true) ?: LocalDate.now()
        val daily = state.records[date]

        println()
        println("Отчёт за ${date.format(DATE_FORMAT)}")
        if (daily == null || daily.meals.isEmpty()) {
            println("Записей за этот день нет.")
            return
        }

        daily.meals.sortedBy { it.type.order }.forEach { meal ->
            println("${meal.type.title}:")
            if (meal.items.isEmpty()) {
                println("- Нет записей")
            } else {
                meal.items.forEach { item ->
                    val product = findProductByName(item.productName)
                    if (product == null) {
                        println("- ${item.productName} (${item.quantity}г): продукт удалён из справочника")
                    } else {
                        val stats = NutritionCalculator.itemStats(product, item.quantity)
                        println(
                            "- ${item.productName} (${item.quantity}г): ${stats.totalCalories.f1()} ккал, " +
                                "Б:${stats.totalProtein.f1()}г, Ж:${stats.totalFat.f1()}г, У:${stats.totalCarbs.f1()}г"
                        )
                    }
                }
            }
        }

        val total = NutritionCalculator.dailyStats(daily, state.products)
        printTotalsWithNorms(total)
    }

    private fun manageProducts() {
        while (true) {
            println()
            println("Управление продуктами")
            println("1. Показать список")
            println("2. Добавить продукт")
            println("3. Редактировать продукт")
            println("4. Удалить продукт")
            println("5. Назад")

            when (readInt("Выберите действие: ", 1, 5)) {
                1 -> printProducts()
                2 -> addProduct()
                3 -> editProduct()
                4 -> deleteProduct()
                5 -> return
            }
        }
    }

    private fun printProducts() {
        println("Список продуктов (${state.products.size}):")
        state.products.sortedBy { it.name.lowercase() }.forEachIndexed { index, product ->
            println(
                "${index + 1}. ${product.name}: ${product.calories.f1()} ккал/100г, " +
                    "Б:${product.protein.f1()} Ж:${product.fat.f1()} У:${product.carbs.f1()}"
            )
        }
    }

    private fun addProduct() {
        val name = readNonBlank("Введите название продукта: ")
        if (findProductByName(name) != null) {
            println("Продукт с таким названием уже существует.")
            return
        }
        val calories = readDouble("Калории (ккал/100г): ", 0.0, 1500.0)
        val protein = readDouble("Белки (г/100г): ", 0.0, 100.0)
        val fat = readDouble("Жиры (г/100г): ", 0.0, 100.0)
        val carbs = readDouble("Углеводы (г/100г): ", 0.0, 100.0)

        state.products += Product(name = name.trim(), calories = calories, protein = protein, fat = fat, carbs = carbs)
        println("Продукт добавлен.")
    }

    private fun editProduct() {
        val name = readNonBlank("Введите название продукта для редактирования: ")
        val product = findProductByName(name)
        if (product == null) {
            println("Продукт не найден.")
            return
        }

        println("Редактирование ${product.name}. Enter оставит текущее значение.")
        val newName = readOptional("Новое название (${product.name}): ").ifBlank { product.name }
        val calories = readOptionalDouble("Калории (${product.calories.f1()}): ", 0.0, 1500.0) ?: product.calories
        val protein = readOptionalDouble("Белки (${product.protein.f1()}): ", 0.0, 100.0) ?: product.protein
        val fat = readOptionalDouble("Жиры (${product.fat.f1()}): ", 0.0, 100.0) ?: product.fat
        val carbs = readOptionalDouble("Углеводы (${product.carbs.f1()}): ", 0.0, 100.0) ?: product.carbs

        val duplicate = state.products.firstOrNull { it !== product && it.name.equals(newName, ignoreCase = true) }
        if (duplicate != null) {
            println("Нельзя переименовать: продукт с таким названием уже есть.")
            return
        }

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

        println("Продукт обновлён.")
    }

    private fun deleteProduct() {
        val name = readNonBlank("Введите название продукта для удаления: ")
        val product = findProductByName(name)
        if (product == null) {
            println("Продукт не найден.")
            return
        }

        val inUse = state.records.values.any { daily ->
            daily.meals.any { meal -> meal.items.any { it.productName.equals(product.name, ignoreCase = true) } }
        }
        if (inUse) {
            println("Удаление запрещено: продукт используется в дневнике.")
            return
        }

        state.products.remove(product)
        println("Продукт удалён.")
    }

    private fun setupProfile() {
        println("Настройка профиля пользователя")
        val age = readInt("Возраст (лет): ", 10, 120)
        val gender = readGender()
        val weight = readDouble("Вес (кг): ", 20.0, 400.0)
        val height = readDouble("Рост (см): ", 100.0, 260.0)
        val activity = readActivityLevel()

        val profile = UserProfile(
            age = age,
            gender = gender,
            weight = weight,
            height = height,
            activityLevel = activity
        )
        state.profile = profile

        val targets = NutritionCalculator.targets(profile)
        println("Профиль сохранён.")
        println("Норма калорий: ${targets.calories.f1()} ккал/сутки")
        println(
            "Нормы БЖУ: Б ${targets.protein.min.f1()}-${targets.protein.max.f1()} г, " +
                "Ж ${targets.fat.min.f1()}-${targets.fat.max.f1()} г, " +
                "У ${targets.carbs.min.f1()}-${targets.carbs.max.f1()} г"
        )
    }

    private fun printWeeklyHistoryAndStats() {
        val referenceDate = readDate("Введите дату недели (дд.мм.гггг) или Enter для текущей недели: ", allowEmpty = true)
            ?: LocalDate.now()
        val weekStart = referenceDate.with(DayOfWeek.MONDAY)
        val weekDates = (0..6).map { weekStart.plusDays(it.toLong()) }
        val records = weekDates.mapNotNull { state.records[it] }.sortedBy { it.date }

        println()
        println("История за неделю ${weekStart.format(DATE_FORMAT)} - ${weekStart.plusDays(6).format(DATE_FORMAT)}")

        if (records.isEmpty()) {
            println("Записей за эту неделю нет.")
            return
        }

        val pages = records.chunked(PAGE_SIZE)
        pages.forEachIndexed { index, page ->
            println("Страница ${index + 1}/${pages.size}")
            page.forEach { daily ->
                val stats = NutritionCalculator.dailyStats(daily, state.products)
                println(
                    "- ${daily.date.format(DATE_FORMAT)}: ${stats.totalCalories.f1()} ккал, " +
                        "Б:${stats.totalProtein.f1()} Ж:${stats.totalFat.f1()} У:${stats.totalCarbs.f1()}"
                )
            }
            if (index < pages.lastIndex) {
                readOptional("Нажмите Enter для следующей страницы...")
            }
        }

        val weeklyStats = NutritionCalculator.weeklyStats(records, state.products)
        println()
        println("Статистика недели:")
        println("Средняя калорийность: ${weeklyStats.average.totalCalories.f1()} ккал")
        println(
            "Средние БЖУ: Б ${weeklyStats.average.totalProtein.f1()} г, " +
                "Ж ${weeklyStats.average.totalFat.f1()} г, У ${weeklyStats.average.totalCarbs.f1()} г"
        )
        println("Динамика калорийности: ${weeklyStats.trend}")

        state.profile?.let { profile ->
            val targets = NutritionCalculator.targets(profile)
            val calorieStatus = statusBySingleTarget(weeklyStats.average.totalCalories, targets.calories, 0.10, 0.20)
            println("Сравнение с нормой калорий (среднее): ${paint(calorieStatus.color, calorieStatus.text)}")
        }
    }

    private fun printTotalsWithNorms(total: NutritionStats) {
        println("Итого за день:")
        println("Калории: ${total.totalCalories.f1()} ккал")
        println("Белки: ${total.totalProtein.f1()} г")
        println("Жиры: ${total.totalFat.f1()} г")
        println("Углеводы: ${total.totalCarbs.f1()} г")

        val profile = state.profile
        if (profile == null) {
            println("Профиль не настроен. Нормы и рекомендации недоступны.")
            return
        }

        val targets = NutritionCalculator.targets(profile)
        println("Норма калорий: ${targets.calories.f1()} ккал")
        println("Норма белков: ${targets.protein.min.f1()}-${targets.protein.max.f1()} г")
        println("Норма жиров: ${targets.fat.min.f1()}-${targets.fat.max.f1()} г")
        println("Норма углеводов: ${targets.carbs.min.f1()}-${targets.carbs.max.f1()} г")

        val caloriesStatus = statusBySingleTarget(total.totalCalories, targets.calories, 0.10, 0.20)
        val proteinStatus = statusByRange(total.totalProtein, targets.protein)
        val fatStatus = statusByRange(total.totalFat, targets.fat)
        val carbsStatus = statusByRange(total.totalCarbs, targets.carbs)

        println(
            "Статус: " +
                "Калории ${paint(caloriesStatus.color, caloriesStatus.text)} | " +
                "Белки ${paint(proteinStatus.color, proteinStatus.text)} | " +
                "Жиры ${paint(fatStatus.color, fatStatus.text)} | " +
                "Углеводы ${paint(carbsStatus.color, carbsStatus.text)}"
        )

        val recommendations = NutritionCalculator.recommendations(total, targets)
        if (recommendations.isNotEmpty()) {
            println("Рекомендации:")
            recommendations.forEach { println("- $it") }
        }
    }

    private fun statusBySingleTarget(value: Double, target: Double, warnRatio: Double, criticalRatio: Double): MetricStatus {
        val diff = if (target == 0.0) 0.0 else (value - target) / target
        return when {
            abs(diff) <= warnRatio -> MetricStatus("в норме", AnsiColor.GREEN)
            abs(diff) <= criticalRatio -> MetricStatus("умеренное отклонение", AnsiColor.YELLOW)
            else -> MetricStatus("критическое отклонение", AnsiColor.RED)
        }
    }

    private fun statusByRange(value: Double, range: TargetRange): MetricStatus {
        if (value in range.min..range.max) return MetricStatus("в норме", AnsiColor.GREEN)

        val nearLower = value < range.min && value >= range.min * 0.8
        val nearUpper = value > range.max && value <= range.max * 1.2
        return if (nearLower || nearUpper) {
            MetricStatus("умеренное отклонение", AnsiColor.YELLOW)
        } else {
            MetricStatus("критическое отклонение", AnsiColor.RED)
        }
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
            println("Не удалось загрузить данные (${e.message}). Загружены значения по умолчанию.")
            AppState(products = defaultProducts().toMutableList())
        }
    }

    private fun saveState() {
        val file = File(STORAGE_FILE)
        mapper.writeValue(file, state)
    }

    private fun findProductByName(name: String): Product? =
        state.products.firstOrNull { it.name.equals(name.trim(), ignoreCase = true) }

    private fun readMealType(): MealType {
        println("Выберите тип приёма пищи:")
        MealType.entries.forEach { println("${it.order}. ${it.title}") }
        val number = readInt("Ваш выбор: ", 1, MealType.entries.size)
        return MealType.entries.first { it.order == number }
    }

    private fun readGender(): Gender {
        println("Пол:")
        Gender.entries.forEachIndexed { index, value -> println("${index + 1}. ${value.title}") }
        val number = readInt("Ваш выбор: ", 1, Gender.entries.size)
        return Gender.entries[number - 1]
    }

    private fun readActivityLevel(): ActivityLevel {
        println("Уровень активности:")
        ActivityLevel.entries.forEachIndexed { index, value ->
            println("${index + 1}. ${value.title} (коэфф. ${value.coefficient})")
        }
        val number = readInt("Ваш выбор: ", 1, ActivityLevel.entries.size)
        return ActivityLevel.entries[number - 1]
    }

    private fun readProductNameOrList(): String {
        println("Введите название продукта (или ? для списка):")
        while (true) {
            val value = readNonBlank("-> ")
            if (value == "?") {
                printProducts()
                continue
            }
            return value
        }
    }

    private fun readChoice(prompt: String, options: List<String>): String {
        while (true) {
            print(prompt)
            val value = readRequiredLine().trim().lowercase()
            if (value in options) return value
            println("Введите один из вариантов: ${options.joinToString("/")}")
        }
    }

    private fun readDate(prompt: String, allowEmpty: Boolean): LocalDate? {
        while (true) {
            print(prompt)
            val value = readRequiredLine().trim()
            if (allowEmpty && value.isEmpty()) return null
            try {
                return LocalDate.parse(value, DATE_FORMAT)
            } catch (_: DateTimeParseException) {
                println("Некорректная дата. Формат: дд.мм.гггг")
            }
        }
    }

    private fun readInt(prompt: String, min: Int, max: Int): Int {
        while (true) {
            print(prompt)
            val value = readRequiredLine().trim()
            val parsed = value.toIntOrNull()
            if (parsed != null && parsed in min..max) return parsed
            println("Введите целое число от $min до $max.")
        }
    }

    private fun readDouble(prompt: String, min: Double, max: Double): Double {
        while (true) {
            val parsed = readOptionalDouble(prompt, min, max)
            if (parsed != null) return parsed
            println("Введите число от ${min.f1()} до ${max.f1()}.")
        }
    }

    private fun readOptionalDouble(prompt: String, min: Double, max: Double): Double? {
        while (true) {
            print(prompt)
            val value = readRequiredLine().trim().replace(',', '.')
            if (value.isEmpty()) return null
            val parsed = value.toDoubleOrNull()
            if (parsed != null && parsed in min..max) return parsed
            println("Введите число от ${min.f1()} до ${max.f1()} или Enter.")
        }
    }

    private fun readNonBlank(prompt: String): String {
        while (true) {
            print(prompt)
            val value = readRequiredLine().trim()
            if (value.isNotBlank()) return value
            println("Значение не может быть пустым.")
        }
    }

    private fun readOptional(prompt: String): String {
        print(prompt)
        return readRequiredLine().trim()
    }

    private fun readRequiredLine(): String {
        return readlnOrNull() ?: throw EndOfInputException()
    }

    private fun paint(color: AnsiColor, text: String): String = "${color.code}$text${AnsiColor.RESET.code}"
}

private class EndOfInputException : RuntimeException()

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
    val color: AnsiColor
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

enum class AnsiColor(val code: String) {
    GREEN("\u001B[32m"),
    YELLOW("\u001B[33m"),
    RED("\u001B[31m"),
    RESET("\u001B[0m")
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
