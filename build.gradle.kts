plugins {
    kotlin("jvm") version "1.9.25"
    application
}

group = "com.badwolf"
version = "1.0.0"

repositories {
    mavenCentral()
}

dependencies {
    implementation("org.apache.commons:commons-csv:1.12.0")
    implementation("com.fasterxml.jackson.module:jackson-module-kotlin:2.18.2")
    implementation("com.fasterxml.jackson.datatype:jackson-datatype-jsr310:2.18.2")
    implementation("com.github.lgooddatepicker:LGoodDatePicker:11.2.1")
    implementation("com.formdev:flatlaf:3.5")
}

application {
    mainClass.set("MainKt")
}

tasks.named<JavaExec>("run") {
    standardInput = System.`in`
}
