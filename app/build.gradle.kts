plugins {
    id("com.android.application")
}

android {
    namespace = "ru.kwork.demo"
    compileSdk = 37
    enableKotlin = false

    defaultConfig {
        applicationId = "ru.kwork.demo"
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"
    }

    flavorDimensions += "site"

    productFlavors {
        create("studio") { dimension = "site"; applicationIdSuffix = ".studio" }
        create("trails") { dimension = "site"; applicationIdSuffix = ".trails" }
        create("ceramics") { dimension = "site"; applicationIdSuffix = ".ceramics" }
        create("cinema") { dimension = "site"; applicationIdSuffix = ".cinema" }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    compileOnly("org.jetbrains:annotations:23.0.0")
}
