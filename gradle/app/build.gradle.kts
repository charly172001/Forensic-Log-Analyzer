plugins {
  id("com.android.application")
  id("org.jetbrains.kotlin.android")
  id("kotlin-kapt")
}

android {
  namespace = "com.example.forensic"
  compileSdk = 34
  defaultConfig {
    applicationId = "com.example.forensic"
    minSdk = 24
    targetSdk = 34
    versionCode = 1
    versionName = "1.0"
    vectorDrawables { useSupportLibrary = true }
  }
  buildTypes {
    release {
      isMinifyEnabled = false
      proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
    }
  }
  buildFeatures { viewBinding = true }
}

dependencies {
  implementation("androidx.core:core-ktx:1.13.1")
  implementation("androidx.appcompat:appcompat:1.7.0")
  implementation("com.google.android.material:material:1.12.0")
  implementation("androidx.activity:activity-ktx:1.9.2")
  implementation("androidx.recyclerview:recyclerview:1.3.2")
  implementation("com.squareup.moshi:moshi-kotlin:1.15.1")
  kapt("com.squareup.moshi:moshi-kotlin-codegen:1.15.1")
}
