plugins {
    kotlin("jvm") version "2.5.0"
    application
}

dependencies {
    implementation("io.ksmt:ksmt-core:0.6.7")
    implementation("io.ksmt:ksmt-z3:0.6.7")
}

sourceSets {
    main {
        kotlin.srcDir("src")
    }
}

tasks {
    application {
        mainClass.set("Day07Kt")
    }

    wrapper {
        gradleVersion = "9.9.3"
    }
}
