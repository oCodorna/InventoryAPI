import org.apache.tools.ant.filters.ReplaceTokens

plugins {
    java
    `java-library`
    id("com.gradleup.shadow") version "9.6.1"
    `maven-publish`
}


group = "com.github.oCodorna"
version = "2.2.0"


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

    testImplementation(platform("org.junit:junit-bom:6.1.3"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
    testAnnotationProcessor("org.projectlombok:lombok:$lombokVersion")
}

tasks.processResources {
    from(sourceSets.main.get().resources.srcDirs) {
        filter(ReplaceTokens::class, "tokens" to mapOf("version" to project.version))
        duplicatesStrategy = DuplicatesStrategy.INCLUDE
    }
}

// src/test tem o plugin de exemplo e os testes de unidade (JUnit)
tasks.test {
    useJUnitPlatform()
    // o plugin de exemplo precisa do servidor para carregar; só as classes *Test rodam
    include("**/*Test.class")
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