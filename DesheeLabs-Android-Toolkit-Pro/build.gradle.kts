plugins {
    java
    id("org.jetbrains.intellij.platform") version "2.3.0"
}
group = "com.desheelabs"
version = "0.1.0"
repositories {
    mavenCentral()
    intellijPlatform { defaultRepositories() }
}
dependencies {
    intellijPlatform {
        val localIde = providers.gradleProperty("localIdePath").orNull
        if (localIde != null) local(localIde) else intellijIdeaCommunity("2024.3.1")
        pluginVerifier()
    }
}
java {
    toolchain { languageVersion.set(JavaLanguageVersion.of(21)) }
}
intellijPlatform {
    pluginConfiguration {
        ideaVersion {
            sinceBuild.set("243")
            untilBuild.set(provider { null })
        }
    }
}
tasks.register<JavaExec>("smokeTest") {
    dependsOn(tasks.testClasses)
    classpath = sourceSets.test.get().runtimeClasspath
    mainClass.set("com.desheelabs.androidtoolkit.TemplateSmokeTest")
}

tasks.register<JavaExec>("panelSmokeTest") {
    dependsOn(tasks.testClasses)
    classpath = sourceSets.test.get().runtimeClasspath
    mainClass.set("com.desheelabs.androidtoolkit.PanelSmokeTest")
}
