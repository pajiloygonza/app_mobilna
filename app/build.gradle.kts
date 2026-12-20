import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.paparazzi)
}

android {
    namespace = "com.studenttaskmanager"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.studenttaskmanager"
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "0.1.0"

        val useDemoData = providers.gradleProperty("useDemoData").orElse("false").get().toBoolean()
        buildConfigField("boolean", "USE_DEMO_DATA", useDemoData.toString())
    }

    buildTypes {
        debug {
            // HTTP tylko lokalnie: emulator → localhost komputera (10.0.2.2), port z docker-compose.
            val url = providers.gradleProperty("apiBaseUrlDebug").get()
            buildConfigField("String", "API_BASE_URL", "\"$url\"")
        }
        release {
            isMinifyEnabled = false
            val url = providers.gradleProperty("apiBaseUrlRelease").get()
            require(url.startsWith("https://")) { "apiBaseUrlRelease musi używać HTTPS: $url" }
            buildConfigField("String", "API_BASE_URL", "\"$url\"")
        }
    }

    testOptions {
        unitTests.all { test ->
            // Test na żywym backendzie: ./gradlew testDebugUnitTest -PliveApiUrl=http://localhost:8080/
            providers.gradleProperty("liveApiUrl").orNull?.let { test.systemProperty("liveApiUrl", it) }
        }
    }

    buildFeatures {
        viewBinding = true
        buildConfig = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.activity.ktx)
    implementation(libs.androidx.constraintlayout)
    implementation(libs.androidx.recyclerview)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.material)
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.retrofit)
    implementation(libs.retrofit.converter.gson)
    implementation(libs.okhttp.logging)

    testImplementation(libs.junit)
    testImplementation(libs.okhttp.mockwebserver)
    testImplementation(libs.kotlinx.coroutines.test)
}
