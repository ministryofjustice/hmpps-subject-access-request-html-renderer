plugins {

  id("uk.gov.justice.hmpps.gradle-spring-boot") version "11.1.2"
  kotlin("plugin.spring") version "2.4.21"
}

configurations {
  testImplementation { exclude(group = "org.junit.vintage") }
}

// Required to fix issue with aws.sdk.kotlin:s3 that causes tests to hang.
ext["kotlin-coroutines.version"] = "1.11.0"

dependencies {
  implementation("uk.gov.justice.service.hmpps:hmpps-kotlin-spring-boot-starter:3.1.0")
  implementation("org.springframework.boot:spring-boot-starter-webclient")
  implementation("org.springframework.boot:spring-boot-starter-webflux")
  implementation("org.springframework.boot:spring-boot-starter-flyway")
  implementation("org.springdoc:springdoc-openapi-starter-webmvc-ui:3.2.0")
  // Temporarily pin swagger-ui for dompurify issues CVE-2026-11680(2-4)
  constraints {
    implementation("org.webjars:swagger-ui:5.34.1")
  }

  implementation("com.fasterxml.jackson.datatype:jackson-datatype-jsr310:2.23.0")
  implementation("org.springframework.boot:spring-boot-starter-mustache")
  implementation("org.springframework.boot:spring-boot-jackson2")
  implementation("com.github.jknack:handlebars:4.5.8")
  implementation("org.springframework.boot:spring-boot-starter-data-jpa")
  implementation("aws.sdk.kotlin:s3:1.9.44")

  implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core")
  implementation("org.jetbrains.kotlinx:kotlinx-coroutines-reactor")
  implementation("io.opentelemetry:opentelemetry-extension-kotlin:1.68.0")
  implementation("uk.gov.justice.service.hmpps:hmpps-subject-access-request-lib:2.12.0")
  implementation("com.github.ben-manes.caffeine:caffeine:3.3.1")
  implementation("org.apache.tika:tika-core:3.2.3")
  implementation("commons-io:commons-io:2.20.0")

  runtimeOnly("org.flywaydb:flyway-core")
  runtimeOnly("com.h2database:h2:2.5.252")
  runtimeOnly("org.postgresql:postgresql:42.7.15")
  runtimeOnly("org.flywaydb:flyway-database-postgresql")

  testImplementation("uk.gov.justice.service.hmpps:hmpps-kotlin-spring-boot-starter-test:3.1.0")
  testImplementation("org.springframework.boot:spring-boot-starter-data-jpa-test")
  testImplementation("org.springframework.boot:spring-boot-starter-webclient-test")
  testImplementation("org.springframework.boot:spring-boot-starter-webflux-test")
  testImplementation("org.wiremock:wiremock-standalone:3.13.2")
  testImplementation("io.swagger.parser.v3:swagger-parser:2.1.49") {
    exclude(group = "io.swagger.core.v3")
  }
  testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test")
  testImplementation("org.jsoup:jsoup:1.24.1")
}

kotlin {
  jvmToolchain(25)
}

tasks {
  withType<org.jetbrains.kotlin.gradle.tasks.KotlinCompile> {
    compilerOptions.jvmTarget = org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_25
  }
}

tasks.register<TemplateGenerator>("generateReport") {
  group = "templates"
  description = "Generate subject access report HTML for the specified service name"
  classpath = sourceSets["test"].runtimeClasspath
  mainClass = "uk.gov.justice.digital.hmpps.subjectaccessrequesthtmlrenderer.templateGenerator.TemplateDevelopmentUtilKt"
  environment = mapOf("TEST_RESOURCES_DIR" to project.rootDir.resolve("src/test/resources"))
}

abstract class TemplateGenerator : JavaExec() {
  private lateinit var serviceName: String
  private var noData: Boolean = false

  @Option(
    option = "service",
    description = "The service name to generate report html for e.g 'hmpps-book-secure-move-api'",
  )
  fun setServiceName(serviceName: String) {
    this.serviceName = serviceName
  }

  @Option(
    option = "noData",
    description = "If set will generate report with no data for the selected service",
  )
  fun setServiceName() {
    this.noData = true
  }

  @Input
  fun getServiceName(): String = serviceName

  @Input
  fun isNoData(): Boolean = noData

  @TaskAction
  fun generate() {
    args(this.serviceName, this.noData)
    super.exec()
  }
}
