plugins {
    java
    id("com.gradleup.shadow") version "9.6.1"
    id("xyz.jpenilla.run-paper") version "3.1.0"
}

group = "me.eren"
version = "1.0.1"

java {
    toolchain.languageVersion.set(JavaLanguageVersion.of(25))
}

repositories {
    mavenCentral()
    maven("https://repo.papermc.io/repository/maven-public/")
    maven("https://jitpack.io") // VaultAPI — Free plugin, no license dep
}

dependencies {
    compileOnly("io.papermc.paper:paper-api:26.3.build.244-stable")
    compileOnly("com.github.MilkBowl:VaultAPI:1.7.1")
    testImplementation("com.github.MilkBowl:VaultAPI:1.7.1")

    testImplementation(platform("org.junit:junit-bom:6.1.3"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
    // Tests exercise real Bukkit/Paper API objects against the same jar.
    testImplementation("io.papermc.paper:paper-api:26.3.build.244-stable")
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
    options.release.set(25)
}

tasks.processResources {
    val props = mapOf("version" to project.version)
    inputs.properties(props)
    filesMatching("paper-plugin.yml") { expand(props) }
}

tasks.shadowJar {
    archiveClassifier.set("")
    exclude("README.md", "README", "CONTRIBUTING.md", "CONTRIBUTING.mc")
}

tasks.named("jar") { enabled = false }
tasks.named("build") { dependsOn("shadowJar") }

tasks.withType<xyz.jpenilla.runpaper.task.RunServer>().configureEach {
    minecraftVersion("26.3")
}

tasks.test {
    useJUnitPlatform()
}

apply(from = "/home/eren/Desktop/work/personal/AzObfuscator/gradle/azobfuscator.gradle.kts")


