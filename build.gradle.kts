plugins {
    java
    id("org.jetbrains.intellij.platform") version "2.20.1"
}

group = "dev.davidmayr"
version = providers.gradleProperty("pluginVersion").getOrElse("1.0.0")

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(25))
    }
}

repositories {
    mavenCentral()
    intellijPlatform {
        defaultRepositories()
    }
}

dependencies {
    intellijPlatform {
        val localIdePath = providers.gradleProperty("localIdePath").orNull
        if (!localIdePath.isNullOrBlank()) {
            local(localIdePath)
        } else {
            intellijIdea("2026.3.2")
        }

        bundledPlugin("Git4Idea")
        bundledModule("intellij.platform.vcs.impl.shared")
        bundledModule("intellij.platform.vcs.dvcs.impl.shared")
        bundledModule("intellij.vcs.git.shared")
    }
}

tasks {
    withType<JavaCompile>().configureEach {
        options.release.set(25)
    }
}

intellijPlatform {
    buildSearchableOptions = false

    pluginConfiguration {
        name = "Submodule Grouping Fix (Split Mode)"
        ideaVersion {
            sinceBuild = "263.9005"
            untilBuild = "263.*"
        }
    }

    pluginVerification {
        ides {
            recommended()
        }
    }
}
