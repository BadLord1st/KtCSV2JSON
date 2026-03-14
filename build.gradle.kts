plugins {
    application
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
    implementation("org.xerial:sqlite-jdbc:3.49.1.0")
    testImplementation(platform("org.junit:junit-bom:5.12.2"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.test {
    useJUnitPlatform()
}

tasks.withType<JavaExec>().configureEach {
    standardInput = System.`in`
}

application {
    mainClass = "com.badwolf.contacts.ContactsApplication"
}

tasks.register<JavaExec>("runContacts") {
    group = "application"
    description = "Runs the SQLite contacts console application"
    classpath = sourceSets.main.get().runtimeClasspath
    mainClass.set("com.badwolf.contacts.ContactsApplication")
}
