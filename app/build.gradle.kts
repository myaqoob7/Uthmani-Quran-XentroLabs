plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.navigation.safe.args)
    alias(libs.plugins.ksp.plugin)
    alias(libs.plugins.google.services)
    alias(libs.plugins.crashlytics)
}

android {
    namespace = "com.uthmani.quran.holyquran"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.uthmani.quran.holyquran"
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "1.0.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    // The Uthmani Mushaf pages, delivered with the install (install-time asset pack)
    assetPacks += listOf(":uthmani_pages")

    // Asset packs only reach the device through an App Bundle from Google Play. Debug builds
    // (installed as an APK from Android Studio) carry the pages in the APK instead.
    sourceSets {
        getByName("debug") {
            assets.directories.add("../uthmani_pages/src/main/assets")
        }
    }

    bundle {
        language {
            enableSplit = false
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            resValue("string", "admob_app_id", "ca-app-pub-3940256099942544~3347511713")
        }
        debug {
            isMinifyEnabled = false
            isShrinkResources = false
            resValue("string", "admob_app_id", "ca-app-pub-3940256099942544~3347511713")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        viewBinding = true
        buildConfig = true
        resValues = true
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.activity.ktx)
    implementation(libs.androidx.fragment.ktx)
    implementation(libs.androidx.constraintlayout)
    implementation(libs.androidx.viewpager2)
    implementation(libs.androidx.exifinterface)

    // Responsive layout sizes
    implementation(libs.sdp)
    implementation(libs.ssp)

    // Navigation components
    implementation(libs.navigation.fragment)
    implementation(libs.navigation.ui)

    // ViewModel and LiveData
    implementation(libs.lifecycle.livedata)
    implementation(libs.lifecycle.viewmodel)
    implementation(libs.lifecycle.process)
    implementation(libs.kotlinx.coroutines.android)

    // Koin Dependency injection library
    implementation(libs.koin)

    // Room Database
    implementation(libs.room.ktx)
    ksp(libs.room.compiler)

    // Splash Screen API
    implementation(libs.splashscreen)

    // Firebase
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.analytics)
    implementation(libs.firebase.crashlytics)
    implementation(libs.firebase.messaging)
    implementation(libs.firebase.config)

    // JSON (de)serialization (ads config)
    implementation(libs.gson)

    // Admob Ads (+ UMP consent)
    implementation(libs.play.services.ads)

    // In-App subscriptions
    implementation(libs.sonicinapp)

    // Notification images
    implementation(libs.glide)

    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
}
