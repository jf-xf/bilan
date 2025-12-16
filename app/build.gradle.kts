plugins {
    id("com.android.application")
}

android {
    namespace = "com.navy.calculator.tool"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.navy.calculator.tool"
        minSdk = 24
        targetSdk = 34
        versionCode = 2
        versionName = "1.0-safe"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        // 启用 BuildConfig 字段
        buildConfigField("String", "APP_TYPE", "\"LOCAL_CALCULATOR\"")
        buildConfigField("boolean", "REQUIRES_NETWORK", "false")
        buildConfigField("boolean", "REQUIRES_PERMISSIONS", "false")
    }

    // 正确启用 buildConfig 功能
    buildFeatures {
        buildConfig = true
        viewBinding = false
        dataBinding = false
        aidl = false
        renderScript = false
        resValues = false
        shaders = false
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            isDebuggable = false
            isJniDebuggable = false
            // 移除了过时的 isRenderscriptDebuggable
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
        debug {
            isMinifyEnabled = true
            isShrinkResources = true
            isDebuggable = false
            isJniDebuggable = false
            // 移除了过时的 isRenderscriptDebuggable
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    implementation("androidx.appcompat:appcompat:1.6.1")
    implementation("com.google.android.material:material:1.10.0")
    implementation("androidx.constraintlayout:constraintlayout:2.1.4")
    implementation("androidx.recyclerview:recyclerview:1.3.2")
    implementation("androidx.coordinatorlayout:coordinatorlayout:1.2.0")

    testImplementation("junit:junit:4.13.2")
    androidTestImplementation("androidx.test.ext:junit:1.1.5")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.5.1")
}