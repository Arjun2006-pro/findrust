plugins { id("com.android.application") version "8.13.0" }
android {
 namespace = "rb"
 compileSdk = 36
 defaultConfig { applicationId = "rb.browser"; minSdk = 26; targetSdk = 34; versionCode = 2; versionName = "0.2" }
 compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
 sourceSets.getByName("main").java.setSrcDirs(listOf("src/webview/java"))
}
