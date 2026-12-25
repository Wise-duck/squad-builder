plugins {
    alias(libs.plugins.squadbuilder.android.library)
    alias(libs.plugins.squadbuilder.android.library.compose)
}

android {
    namespace = "com.wiseduck.squadbuilder.core.designsystem"
}

dependencies {
    implementation(libs.compose.shimmer)
}
