plugins {
    java
    application
    id("org.javamodularity.moduleplugin") version "1.8.15"
    id("org.openjfx.javafxplugin") version "0.1.0"
    id("org.beryx.jlink") version "2.25.0"
}

group = "com.aerolinea.dostorres"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

val junitVersion = "5.12.1"

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(25)
    }
}

tasks.withType<JavaCompile> {
    options.encoding = "UTF-8"
}

application {
    mainClass.set("com.aerolinea.dostorres.aerolineadostorres.HelloApplication")
}

javafx {
    version = "21.0.6"
    modules = listOf("javafx.controls", "javafx.fxml")
}

dependencies {
    // Firebase Admin SDK (Cloud Firestore & Auth)
    implementation("com.google.firebase:firebase-admin:9.4.3")

    // Generación de Tickets, Recibos y Pases de Abordar en PDF
    implementation("com.github.librepdf:openpdf:2.0.3")

    // Envío de correos electrónicos tras reservación
    implementation("com.sun.mail:jakarta.mail:2.0.1")

    implementation("com.google.firebase:firebase-admin:9.4.1")

    // Evita advertencias de logs de Firebase en consola
    implementation("org.slf4j:slf4j-simple:2.0.16")

    // ... tus dependencias actuales (javafx, firebase-admin, etc.) ...
    implementation("org.eclipse.angus:angus-mail:2.0.3")

    testImplementation("org.junit.jupiter:junit-jupiter-api:${junitVersion}")
    testRuntimeOnly("org.junit.jupiter:junit-jupiter-engine:${junitVersion}")
}

tasks.withType<Test> {
    useJUnitPlatform()
}

jlink {
    imageZip.set(layout.buildDirectory.file("/distributions/app-${javafx.platform.classifier}.zip"))
    options.set(listOf("--strip-debug", "--compress", "2", "--no-header-files", "--no-man-pages"))
    launcher {
        name = "app"
    }
}
