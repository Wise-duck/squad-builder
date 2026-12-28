import com.android.build.gradle.internal.cxx.configure.gradleLocalProperties

plugins {
    alias(libs.plugins.squadbuilder.android.application)
    alias(libs.plugins.squadbuilder.android.application.compose)
    alias(libs.plugins.squadbuilder.android.hilt)
    alias(libs.plugins.squadbuilder.android.firebase)
}

android {
    namespace = "com.wiseduck.squadbuilder"

    defaultConfig {
        buildConfigField("String", "KAKAO_NATIVE_APP_KEY", getApiKey("KAKAO_NATIVE_APP_KEY"))
        buildConfigField("String", "GOOGLE_WEB_CLIENT_ID", getReleaseApiKey("GOOGLE_WEB_CLIENT_ID"))
        manifestPlaceholders["KAKAO_NATIVE_APP_KEY"] = getApiKey("KAKAO_NATIVE_APP_KEY").trim('"')
    }

    buildFeatures {
        buildConfig = true
    }

    buildTypes {
        getByName("debug") {
            buildConfigField("String", "ADMOB_APP_ID", "\"ca-app-pub-3940256099942544~3347511713\"")
            buildConfigField("String", "ADMOB_BANNER_ID", "\"ca-app-pub-3940256099942544/6300978111\"")
            manifestPlaceholders["ADMOB_APP_ID"] = "ca-app-pub-3940256099942544~3347511713"
        }

        getByName("release") {
            buildConfigField("String", "ADMOB_APP_ID", getReleaseApiKey("PROD_ADMOB_APP_ID"))
            buildConfigField("String", "ADMOB_BANNER_ID", getReleaseApiKey("PROD_ADMOB_BANNER_ID"))
            manifestPlaceholders["ADMOB_APP_ID"] = getReleaseApiKey("PROD_ADMOB_APP_ID").trim('"')
        }
    }
}

ksp {
    arg("circuit.codegen.mode", "hilt")
}

composeStabilityAnalyzer {
    enabled.set(true)
}

dependencies {
    implementation(projects.core.common)
    implementation(projects.core.data.api)
    implementation(projects.core.data.impl)
    implementation(projects.core.datastore.api)
    implementation(projects.core.datastore.impl)
    implementation(projects.core.designsystem)
    implementation(projects.core.model)
    implementation(projects.core.network)
    implementation(projects.core.ui)

    implementation(projects.feature.main)
    implementation(projects.feature.screens)
    implementation(projects.feature.splash)
    implementation(projects.feature.home)
    implementation(projects.feature.settings)
    implementation(projects.feature.onboarding)
    implementation(projects.feature.login)
    implementation(projects.feature.webview)
    implementation(projects.feature.detail)
    implementation(projects.feature.edit)

    implementation(libs.bundles.circuit)
    implementation(libs.kakao.auth)

    api(libs.circuit.codegen.annotation)
    ksp(libs.circuit.codegen.ksp)
}

fun getApiKey(propertyKey: String): String {
    return gradleLocalProperties(rootDir, providers).getProperty(propertyKey)
        ?: throw GradleException("local.properties에 '$propertyKey' 값이 없습니다.")
}

fun isReleaseBuildRequested(): Boolean =
    gradle.startParameter.taskNames.any { it.contains("release", ignoreCase = true) }

/**
 * release 전용 키. release 태스크를 실행할 때는 반드시 있어야 하고,
 * 그 외(Sync, debug 빌드)에는 없으면 경고만 남기고 빈 값으로 대체한다.
 */
fun getReleaseApiKey(propertyKey: String): String {
    val value = gradleLocalProperties(rootDir, providers).getProperty(propertyKey)
        ?.takeUnless { it.trim().trim('"').isBlank() }
    if (value != null) return value

    if (isReleaseBuildRequested()) {
        throw GradleException("release 빌드에는 local.properties의 '$propertyKey' 값이 필요합니다.")
    }
    logger.warn("w: local.properties에 '$propertyKey'가 없어 release 설정을 빈 값으로 대체합니다. (debug 빌드에는 영향 없음)")
    return "\"\""
}
