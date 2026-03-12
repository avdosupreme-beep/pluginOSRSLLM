plugins {
    java
}

group = "com.osrsllm"
version = "0.1.0"

val runeLiteVersion = (findProperty("runeLiteVersion") as String?) ?: "latest.release"
val pluginMainClass = "com.osrsllm.plugin.OsrsLlmPlugin"

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(11))
    }
}

repositories {
    mavenCentral()
    maven(url = "https://repo.runelite.net")
}

dependencies {
    compileOnly("net.runelite:client:$runeLiteVersion")
    compileOnly("org.projectlombok:lombok:1.18.34")
    annotationProcessor("org.projectlombok:lombok:1.18.34")
}

tasks.withType<JavaCompile> {
    options.encoding = "UTF-8"
}

tasks.jar {
    manifest {
        attributes["Plugin-Class"] = pluginMainClass
    }
}
