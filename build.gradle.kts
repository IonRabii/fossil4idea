plugins {
    id("java")
    id("org.jetbrains.intellij.platform") version "2.10.5"
}

group = "org.github.irengrig"
version = "0.2.0"

repositories {
    mavenCentral()
    intellijPlatform {
        defaultRepositories()
    }
}

dependencies {
    intellijPlatform {
        create("IC", "2025.1")
        testFramework(org.jetbrains.intellij.platform.gradle.TestFrameworkType.Platform)
//        pluginVerifier()
//        zipSigner()
//        instrumentationTools()
    }

    testImplementation("junit:junit:4.13.2")
    testRuntimeOnly("org.junit.vintage:junit-vintage-engine:5.11.0")
}

intellijPlatform {
    buildSearchableOptions = false
    pluginConfiguration {
        ideaVersion {
            sinceBuild = "250"
        }
        changeNotes = """
            <h3>0.2.0</h3>
            <ul>
                <li>Migrated to IntelliJ Platform 250+ compatibility</li>
                <li>Updated deprecated APIs to modern equivalents</li>
                <li>Added Gradle-based build system</li>
            </ul>
        """.trimIndent()
    }
}

tasks {
    withType<JavaCompile> {
        sourceCompatibility = "21"
        targetCompatibility = "21"
    }
    test {
        useJUnitPlatform()
    }
}
