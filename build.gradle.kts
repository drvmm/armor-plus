plugins {
    java
    id("io.papermc.paperweight.userdev") version "2.0.0-beta.24"
}

group = "fr.drvm"
version = "3.1.0"

java {
    toolchain.languageVersion = JavaLanguageVersion.of(25)
}

dependencies {
    testImplementation(platform("org.junit:junit-bom:6.1.3"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
    paperweight.paperDevBundle("26.3.build.278-stable")
}

tasks {
    compileJava {
        options.encoding = "UTF-8"
        options.compilerArgs.add("-Xlint:all,-processing,-classfile")
    }
    test {
        useJUnitPlatform()
    }
    processResources {
        val props = mapOf("version" to project.version)
        inputs.properties(props)
        filesMatching("plugin.yml") { expand(props) }
    }
}

/** Pack de ressources d'exemple, à envoyer aux joueurs avec `resource-pack` dans server.properties. */
val examplePack by tasks.registering(Zip::class) {
    from("example-pack")
    archiveFileName = "example-pack.zip"
    destinationDirectory = layout.buildDirectory.dir("libs")
    isPreserveFileTimestamps = false
    isReproducibleFileOrder = true
}

tasks.assemble {
    dependsOn(examplePack)
}
