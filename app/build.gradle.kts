import java.util.Properties

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.serialization")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "app.soundy"
    compileSdk = 36

    defaultConfig {
        applicationId = "app.soundy"
        minSdk = 24
        targetSdk = 36
        versionCode = 2
        versionName = "0.2.0"

        // Make BuildConfig fields available.
        // IMPORTANT: Keep secrets out of Git (use ~/.gradle/gradle.properties or local.properties).
        buildConfigField("String", "OAUTH_CLIENT_ID", ""${p("SOUNDCLOUD_CLIENT_ID")}"")
        buildConfigField("String", "OAUTH_CLIENT_SECRET", ""${p("SOUNDCLOUD_CLIENT_SECRET")}"")

        buildConfigField("String", "OAUTH_AUTH_ENDPOINT", ""${p("SOUNDCLOUD_AUTH_ENDPOINT", "https://secure.soundcloud.com/authorize")}"")
        buildConfigField("String", "OAUTH_TOKEN_ENDPOINT", ""${p("SOUNDCLOUD_TOKEN_ENDPOINT", "https://secure.soundcloud.com/oauth/token")}"")
        buildConfigField("String", "OAUTH_REDIRECT_URI", ""${p("SOUNDCLOUD_REDIRECT_URI", "app.soundy://oauth/callback")}"")
        buildConfigField("String", "OAUTH_SCOPES", ""${p("SOUNDCLOUD_SCOPES", "")}"") // scopes optional for SC
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
        debug { }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

dependencies {
    // Compose (Material 3)
    val composeBom = platform("androidx.compose:compose-bom:2024.10.01")
    implementation(composeBom)
    androidTestImplementation(composeBom)

    implementation("androidx.activity:activity-compose:1.9.3")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-tooling-preview")
    debugImplementation("androidx.compose.ui:ui-tooling")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")

    // Lifecycle / ViewModel in Compose
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.7")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.7")

    // Navigation
    implementation("androidx.navigation:navigation-compose:2.8.5")

    // Browser (Custom Tabs) for OAuth
    implementation("androidx.browser:browser:1.8.0")

    // DataStore for session persistence
    implementation("androidx.datastore:datastore-preferences:1.1.2")

    // Networking
    implementation("com.squareup.retrofit2:retrofit:2.11.0")
    implementation("com.jakewharton.retrofit:retrofit2-kotlinx-serialization-converter:1.0.0")
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.7.3")

    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    implementation("com.squareup.okhttp3:logging-interceptor:4.12.0")

    // Coroutines
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.9.0")
}

/**
 * Reads a Gradle property (recommended: ~/.gradle/gradle.properties),
 * falling back to local.properties if present.
 */
fun p(key: String, defaultValue: String = ""): String {
    val fromGradleProps = providers.gradleProperty(key).orNull
    if (!fromGradleProps.isNullOrBlank()) return fromGradleProps

    val local = Properties()
    val localFile = rootProject.file("local.properties")
    if (localFile.exists()) {
        localFile.inputStream().use(local::load)
        val v = local.getProperty(key)
        if (!v.isNullOrBlank()) return v
    }
    return defaultValue
}
