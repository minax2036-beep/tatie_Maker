plugins {
    id("com.android.application")
}
android {
    namespace = "jp.minax.yukkurivoicetester"
    compileSdk = 34
    defaultConfig {
        applicationId = "jp.minax.yukkurivoicetester"
        minSdk = 25
        targetSdk = 34
        versionCode = 1
        versionName = "0.1.0"
        ndk {
            abiFilters += listOf("arm64-v8a")
        }
    }
    sourceSets {
        getByName("main") {
            jniLibs.srcDirs("src/main/jniLibs")
        }
    }
    buildTypes {
        debug { isMinifyEnabled = false }
        release { isMinifyEnabled = false }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }
}
