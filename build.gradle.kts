plugins {
    kotlin("jvm") version "2.5.0-RC2"
}

dependencies {
    implementation("org.choco-solver:choco-solver:6.0.2")
}

sourceSets {
    main {
        kotlin.srcDir("src")
    }
}

tasks {
    wrapper {
        gradleVersion = "9.9.3"
    }
}
