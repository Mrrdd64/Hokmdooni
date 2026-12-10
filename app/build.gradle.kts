plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}
android {
    namespace = "ir.hokmdooni.app"
    compileSdk = 37
    defaultConfig {
        applicationId = "ir.hokmdooni.app"
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "0.1.0"
        manifestPlaceholders["appLabel"] = "حکم‌دونی"
        buildConfigField("String", "PRODUCT_NAME", "\"حکم‌دونی\"")
    }
    signingConfigs {
        create("release") {
            storeFile = file(System.getenv("HOKMDOONI_KEYSTORE_PATH") ?: "release-keystore.jks")
            storePassword = System.getenv("HOKMDOONI_STORE_PASSWORD") ?: ""
            keyAlias = System.getenv("HOKMDOONI_KEY_ALIAS") ?: ""
            keyPassword = System.getenv("HOKMDOONI_KEY_PASSWORD") ?: ""
        }
    }
    buildTypes {
        getByName("release") {
            signingConfig = signingConfigs.getByName("release")
            isMinifyEnabled = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }
    buildFeatures { compose = true; buildConfig = true }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}
dependencies {
    implementation(project(":core:designsystem"))
    implementation(project(":core:game"))
    implementation(project(":feature:home"))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.foundation)
    implementation(libs.androidx.compose.animation)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui.tooling.preview)
    debugImplementation(libs.androidx.compose.ui.tooling)
}
