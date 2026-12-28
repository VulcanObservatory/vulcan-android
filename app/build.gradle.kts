plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "org.vulcao.app"
    compileSdk = 35

    defaultConfig {
        applicationId = "org.vulcao.app"
        minSdk = 24
        targetSdk = 35
        // CI passes the run number so every build installs over the previous one.
        versionCode = (project.findProperty("appVersionCode") as String?)?.toInt() ?: 1
        versionName = (project.findProperty("appVersionName") as String?) ?: "1.0.0"
    }

    // The release build is signed with the default debug key (~/.android/debug.keystore,
    // created by the CI workflow before the build) so the APK installs straight from
    // the download page. Play Store uploads need a real keystore, added later as a secret.
    buildTypes {
        release {
            isMinifyEnabled = false
            signingConfig = signingConfigs.getByName("debug")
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
    implementation("androidx.appcompat:appcompat:1.7.0")
    implementation("androidx.swiperefreshlayout:swiperefreshlayout:1.1.0")
    testImplementation("junit:junit:4.13.2")
}
