plugins {
    application
    kotlin("jvm") version "2.1.21"
}

application {
    mainClass.set("com.dniprohes.ApplicationKt")
}

group = "com.example"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

dependencies {
    implementation(kotlin("stdlib"))
    implementation("org.apache.kafka:kafka-clients:3.7.0")
    implementation("org.slf4j:slf4j-api:2.0.9")
    implementation("org.slf4j:slf4j-simple:2.0.9")
    implementation("com.fasterxml.jackson.core:jackson-databind:2.15.2")
    implementation("com.fasterxml.jackson.module:jackson-module-kotlin:2.15.2")
    
    // Cassandra dependencies
    implementation("com.datastax.oss:java-driver-core:4.14.0")
    implementation("com.datastax.oss:java-driver-query-builder:4.14.0")
    implementation("com.datastax.oss:java-driver-mapper-runtime:4.14.0")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.5.2")

    testImplementation(kotlin("test"))
}

tasks.test {
    useJUnitPlatform()
}
kotlin {
    jvmToolchain(21)
}