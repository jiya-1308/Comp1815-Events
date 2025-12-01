plugins {
    scala
    id("com.github.maiflai.scalatest") version "0.33"
}
dependencies {
    implementation(project(":domain"))
    implementation("org.scala-lang:scala-library:2.13.14")
    implementation("org.jetbrains.kotlin:kotlin-stdlib:1.9.24")
    testImplementation("org.scalatest:scalatest_2.13:3.2.19")
}
