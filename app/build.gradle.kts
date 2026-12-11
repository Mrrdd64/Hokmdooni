import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
}

val productConfig = Properties().apply {
    val configFile = rootProject.file("product/app-config/product.properties")
    if (configFile.isFile) configFile.reader(Charsets.UTF_8).use { load(it) }
}
val productName = productConfig.getProperty("product.name", "حکم‌دونی")
val productApplicationId = productConfig.getProperty("product.applicationId", "ir.hokmdooni.app")
val escapedProductName = productName.replace("\\", "\\\\").replace("\"", "\\\"")

android {
    namespace = "ir.hokmdooni.app"
    compileSdk = 37
    defaultConfig {
        applicationId = productApplicationId
        minSdk = 26
        targetSdk = 36
        versionCode = 7
        versionName = "0.6.1"
        manifestPlaceholders["appLabel"] = productName
        buildConfigField("String", "PRODUCT_NAME", "\"$escapedProductName\"")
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
    buildFeatures { viewBinding = true; buildConfig = true }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}
dependencies {
    implementation(project(":core:game"))
    implementation(project(":core:data"))
    implementation(libs.androidx.core)
    implementation(libs.androidx.activity.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    implementation(libs.kotlinx.coroutines.android)
}