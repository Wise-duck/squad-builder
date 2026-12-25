plugins {
    alias(libs.plugins.squadbuilder.android.feature)
}

android {
    namespace = "com.wiseduck.squadbuilder.feature.detail"
}

ksp {
    arg("circuit.codegen.mode", "hilt")
}

dependencies {
    testImplementation(libs.junit)
}
