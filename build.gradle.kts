plugins {
	java
	id("com.gradleup.shadow") version "8.3.6"
	id("maven-publish")
}

repositories {
	mavenCentral()
	maven("https://repo.papermc.io/repository/maven-public/")
}

dependencies {
	implementation("org.yaml:snakeyaml:2.3")
	compileOnly("io.papermc.paper:paper-api:1.21.6-R0.1-SNAPSHOT")
	testImplementation("org.junit.jupiter:junit-jupiter:5.13.4")

	testImplementation(platform("org.junit:junit-bom:5.13.4"))
	testRuntimeOnly("org.junit.platform:junit-platform-launcher")
	testRuntimeOnly("org.junit.jupiter:junit-jupiter-engine")
	testRuntimeOnly("org.junit.vintage:junit-vintage-engine")

	testImplementation("org.mockbukkit.mockbukkit:mockbukkit-v1.21:4.72.8")
}

java {
	toolchain {
		languageVersion.set(JavaLanguageVersion.of(21))
	}
}

group = "xyz.thejacedev"
version = "0.2.3"

tasks.named<com.github.jengelman.gradle.plugins.shadow.tasks.ShadowJar>("shadowJar") {
	// Relocate embedded dependencies to avoid classpath conflicts for consumers
	relocate("org.yaml.snakeyaml", "xyz.thejacedev.devframework.libs.snakeyaml")
}

tasks.named("assemble") {
	dependsOn(tasks.named("shadowJar"))
}

tasks.named("build") {
	dependsOn(tasks.named("shadowJar"))
}

publishing {
	publications {
		create<MavenPublication>("mavenJava") {
			from(components["shadow"]) // publish shaded artifact as the main one
			groupId = project.group.toString()
			artifactId = project.name
			version = project.version.toString()
		}
	}
	repositories {
		mavenLocal()
	}
}

tasks.named("publishToMavenLocal") {
	dependsOn(tasks.named("shadowJar"))
}

tasks.test {
	useJUnitPlatform()
}


