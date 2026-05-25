plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kandroid)
//    alias(libs.plugins.kapt)
}

android {
    namespace = "fun.qvxnt.cinemaroulette"
    compileSdk = 35

    defaultConfig {
        applicationId = "fun.qvxnt.cinemaroulette"
        minSdk = 33
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }
}

dependencies {
    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.activity)
    implementation(libs.constraintlayout)
    implementation(libs.okhttp3)
    implementation(libs.gson)
    implementation(libs.glide.glide)
    implementation(libs.rf.retrofit)
    implementation(libs.rf.converter)
//    kapt(libs.glide.compiler)
    testImplementation(libs.junit)
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)
}
