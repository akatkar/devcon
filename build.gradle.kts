plugins {
	java
	id("org.springframework.boot") version "4.2.0"
	id("io.spring.dependency-management") version "1.1.7"
}

group = "com.katkar"
version = "0.0.1-SNAPSHOT"

extra["jteVersion"] = "3.2.4"
extra["errorproneVersion"] = "2.50.0"
extra["nullawayVersion"] = "0.14.1"
extra["springAiVersion"] = "2.0.2"
extra["opentelemetryLogbackAppenderVersion"] = "2.34.0-alpha"

java {
	toolchain {
		languageVersion = JavaLanguageVersion.of(27)
	}
}

repositories {
	mavenCentral()
}

dependencyManagement {
	imports {
//		mavenBom("org.springframework.ai:spring-ai-bom:${property("springAiVersion")}")
	}
}

dependencies {
	implementation("org.springframework.boot:spring-boot-starter-data-jdbc")
	implementation("org.springframework.boot:spring-boot-starter-flyway")
	implementation("org.springframework.boot:spring-boot-starter-validation")
	implementation("org.springframework.boot:spring-boot-starter-security")
	implementation("org.springframework.boot:spring-boot-starter-restclient")
//	implementation("org.springframework.ai:spring-ai-starter-model-openai")
	implementation("org.springframework.boot:spring-boot-starter-webmvc")
//	implementation("org.springframework.boot:spring-boot-starter-opentelemetry")
//	implementation("io.opentelemetry.instrumentation:opentelemetry-logback-appender-1.0:${property("opentelemetryLogbackAppenderVersion")}")
	implementation("gg.jte:jte-spring-boot-starter-4:${property("jteVersion")}")
	implementation("org.flywaydb:flyway-database-postgresql")

	runtimeOnly("org.springframework.boot:spring-boot-devtools")
	runtimeOnly("org.springframework.boot:spring-boot-docker-compose")
	runtimeOnly("org.postgresql:postgresql")

	compileOnly("org.projectlombok:lombok")
	annotationProcessor("org.projectlombok:lombok")
	annotationProcessor("org.springframework.boot:spring-boot-configuration-processor")
	annotationProcessor("com.google.errorprone:error_prone_core:${property("errorproneVersion")}")
	annotationProcessor("com.uber.nullaway:nullaway:${property("nullawayVersion")}")

	testImplementation("org.springframework.boot:spring-boot-starter-data-jdbc-test")
	testImplementation("org.springframework.boot:spring-boot-starter-flyway-test")
	testImplementation("org.springframework.boot:spring-boot-starter-validation-test")
	testImplementation("org.springframework.boot:spring-boot-starter-security-test")
	testImplementation("org.springframework.boot:spring-boot-starter-webmvc-test")
//	testImplementation("org.springframework.boot:spring-boot-starter-opentelemetry-test")
	testImplementation("org.springframework.boot:spring-boot-testcontainers")
	testImplementation("org.testcontainers:testcontainers-junit-jupiter")
	testImplementation("org.testcontainers:testcontainers-postgresql")

	testCompileOnly("org.projectlombok:lombok")
	testRuntimeOnly("org.junit.platform:junit-platform-launcher")
	testAnnotationProcessor("org.springframework.boot:spring-boot-configuration-processor")
	testAnnotationProcessor("org.projectlombok:lombok")
	testAnnotationProcessor("com.google.errorprone:error_prone_core:${property("errorproneVersion")}")
	testAnnotationProcessor("com.uber.nullaway:nullaway:${property("nullawayVersion")}")
}

tasks.withType<JavaCompile>().configureEach {
	options.isFork = true
	options.forkOptions.jvmArgs = listOf(
		"--add-exports=jdk.compiler/com.sun.tools.javac.api=ALL-UNNAMED",
		"--add-exports=jdk.compiler/com.sun.tools.javac.file=ALL-UNNAMED",
		"--add-exports=jdk.compiler/com.sun.tools.javac.main=ALL-UNNAMED",
		"--add-exports=jdk.compiler/com.sun.tools.javac.model=ALL-UNNAMED",
		"--add-exports=jdk.compiler/com.sun.tools.javac.parser=ALL-UNNAMED",
		"--add-exports=jdk.compiler/com.sun.tools.javac.processing=ALL-UNNAMED",
		"--add-exports=jdk.compiler/com.sun.tools.javac.tree=ALL-UNNAMED",
		"--add-exports=jdk.compiler/com.sun.tools.javac.util=ALL-UNNAMED",
		"--add-opens=jdk.compiler/com.sun.tools.javac.code=ALL-UNNAMED",
		"--add-opens=jdk.compiler/com.sun.tools.javac.comp=ALL-UNNAMED",
	)
	options.compilerArgs.addAll(
		listOf(
			"-XDcompilePolicy=simple",
			"--should-stop=ifError=FLOW",
			"-Xplugin:ErrorProne -XepDisableAllChecks -Xep:NullAway:ERROR -XepOpt:NullAway:OnlyNullMarked=true -XepOpt:NullAway:JSpecifyMode=true -XepExcludedPaths:.*/src/test/.*|.*/generated-sources/jte/.*",
		),
	)
}

tasks.withType<Test> {
	useJUnitPlatform()
	systemProperty("gg.jte.development-mode", "true")
	systemProperty("gg.jte.use-precompiled-templates", "false")
}
