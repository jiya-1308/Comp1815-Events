plugins {
    kotlin("jvm")
    application
    id("org.openjfx.javafxplugin")
}
kotlin { jvmToolchain(17) }

dependencies {
    implementation(project(":domain"))
    implementation(project(":persistence"))
    implementation(project(":algorithms-scala"))
    testImplementation("org.junit.jupiter:junit-jupiter:5.10.3")
}

javafx {
    version = "21"
    modules = listOf("javafx.controls", "javafx.fxml")
}

application {
    mainClass.set("com.uni.events.AppKt")
}
