plugins {
    java
}

group = "com.badwolf"
version = "1.0.0"

repositories {
    mavenCentral()
}

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(21)
    }
}

dependencies {
    testImplementation(platform("org.junit:junit-bom:5.12.2"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.test {
    useJUnitPlatform()
}

val exerciseMainClasses = linkedMapOf(
    "runExercise1Greeting" to "workbook.Exercise1GreetingApp",
    "runExercise2Sum" to "workbook.Exercise2SumApp",
    "runExercise3CharCount" to "workbook.Exercise3CharacterCountApp",
    "runExercise4MixedTypes" to "workbook.Exercise4MixedTypesApp",
    "runExercise5EvenOdd" to "workbook.Exercise5EvenOddApp",
    "runExercise6MaxOfList" to "workbook.Exercise6MaxOfListApp",
    "runExercise7PasswordCheck" to "workbook.Exercise7PasswordCheckApp"
)

exerciseMainClasses.forEach { (taskName, mainClassName) ->
    tasks.register<JavaExec>(taskName) {
        group = "application"
        description = "Runs ${mainClassName.substringAfterLast('.')}"
        classpath = sourceSets.main.get().runtimeClasspath
        mainClass.set(mainClassName)
        standardInput = System.`in`
    }
}
