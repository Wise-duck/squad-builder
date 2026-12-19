plugins {
    alias(libs.plugins.squadbuilder.android.feature)
    alias(libs.plugins.squadbuilder.test)
}

android {
    namespace = "com.wiseduck.squadbuilder.feature.edit"
}

ksp {
    arg("circuit.codegen.mode", "hilt")
}

dependencies {
    testImplementation(libs.junit)
}
