plugins {
    id("com.android.application") version "9.3.0"

}
android {
    namespace = "rb"
    compileSdk = 37
    defaultConfig { applicationId = "rb.browser"; minSdk = 26; targetSdk = 34; versionCode = 1; versionName = "0.1" }
    compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
}


dependencies { implementation("org.mozilla.geckoview:geckoview-arm64-v8a:162.0.20261218144139") }
