plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
}

val mapsApiKey = providers.gradleProperty("MAPS_API_KEY")
    .orElse(providers.environmentVariable("MAPS_API_KEY"))
    .orElse("")
    .get()

android {
    namespace = "pe.edu.rutautp.android"
    compileSdk = 36

    defaultConfig {
        applicationId = "pe.edu.rutautp.android"
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "0.1.0"
        manifestPlaceholders["MAPS_API_KEY"] = mapsApiKey
        buildConfigField("boolean", "MAPS_API_KEY_CONFIGURED", mapsApiKey.isNotBlank().toString())
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }

    sourceSets["main"].java.srcDir("../../bindings/generated/android")
    sourceSets["main"].assets.srcDir("../../gtfs")
    sourceSets["main"].jniLibs.srcDir(layout.buildDirectory.dir("rust/jniLibs"))

    packaging { jniLibs.useLegacyPackaging = true }
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.icons)
    implementation(libs.androidx.activity.compose)
    implementation(libs.jna.android)
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.maps.compose)
    debugImplementation(libs.androidx.compose.ui.tooling)
}

tasks.register<Exec>("buildRustAndroid") {
    group = "build"
    description = "Builds the shared Rust core for Android ABIs and stages the .so files."
    workingDir(rootProject.projectDir.parentFile)
    commandLine("sh", "tools/build-rust-android.sh")
}
