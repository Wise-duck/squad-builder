plugins {
    alias(libs.plugins.squadbuilder.android.library)
}

android {
    namespace = "com.wiseduck.squadbuilder.core.social"
}

dependencies {
    implementation(projects.core.common)
    implementation(projects.core.model)

    implementation(libs.androidx.credentials)
    implementation(libs.androidx.credentials.play.services.auth)
    implementation(libs.google.id)
    implementation(libs.kakao.auth)
    implementation(libs.kotlinx.coroutines.core)
}
