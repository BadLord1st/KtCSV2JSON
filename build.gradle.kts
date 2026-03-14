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
    testImplementation(platform("org.junit:junit-bom:5.12.2"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.test {
    useJUnitPlatform()
}

application {
    mainClass = "com.badwolf.rps.RpsApplication"
}

tasks.register<JavaExec>("runGame") {
    group = "application"
    description = "Runs the graphical Rock-Paper-Scissors game"
    classpath = sourceSets.main.get().runtimeClasspath
    mainClass.set("com.badwolf.rps.RpsApplication")
}
