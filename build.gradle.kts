import org.apache.tools.ant.filters.ReplaceTokens

plugins {
    java
    `java-library`
    id("com.gradleup.shadow") version "9.6.1"
    `maven-publish`
}


group = "com.github.oCodorna"
version = "2.1.0"


java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(25))
    }
}

tasks.withType<JavaCompile> {
    options.encoding = "UTF-8"
}

repositories {
    mavenCentral()

    maven("https://repo.papermc.io/repository/maven-public/")
}

dependencies {
    compileOnly("io.papermc.paper:paper-api:26.3.build.272-stable")
    compileOnly("org.jetbrains:annotations:26.1.0")
    val lombokVersion = "1.18.48"
    compileOnly("org.projectlombok:lombok:$lombokVersion")
    annotationProcessor("org.projectlombok:lombok:$lombokVersion")

    testCompileOnly("io.papermc.paper:paper-api:26.3.build.272-stable")
    testCompileOnly("org.jetbrains:annotations:26.1.0")
    testCompileOnly("org.projectlombok:lombok:$lombokVersion")
    testAnnotationProcessor("org.projectlombok:lombok:$lombokVersion")
}

tasks.processResources {
    from(sourceSets.main.get().resources.srcDirs) {
        filter(ReplaceTokens::class, "tokens" to mapOf("version" to project.version))
        duplicatesStrategy = DuplicatesStrategy.INCLUDE
    }
}

// src/test é um plugin de exemplo, não tem testes unitários
tasks.test {
    failOnNoDiscoveredTests = false
}

tasks.shadowJar {
    archiveBaseName.set(project.name)
    archiveClassifier.set("")
    archiveVersion.set(project.version.toString())
}


tasks.build {
    dependsOn(tasks.shadowJar)
}


publishing {
    publications {
        create<MavenPublication>("maven") {
            from(components["java"])
        }
    }
}