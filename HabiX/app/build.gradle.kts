plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
}

android {
    namespace = "com.example.habix"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.example.habix"
        minSdk = 24
        targetSdk = 36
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
    buildFeatures {
        viewBinding = true
    }
}

dependencies {

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.activity)
    implementation(libs.androidx.constraintlayout)
    implementation("androidx.coordinatorlayout:coordinatorlayout:1.2.0")
    implementation("androidx.recyclerview:recyclerview:1.3.2")
    implementation("com.google.code.gson:gson:2.10.1")
    implementation("com.github.PhilJay:MPAndroidChart:v3.1.0")
    implementation("androidx.work:work-runtime-ktx:2.9.0")
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
}

// Fail the build if any Java source files are present. We keep Kotlin-only code.
tasks.register("failIfJavaSources") {
    group = "verification"
    description = "Fails the build if any .java files exist under src/."
    doLast {
        val javaFiles = fileTree("src") {
            include("**/*.java")
        }
        if (!javaFiles.isEmpty) {
            val list = javaFiles.files.joinToString(separator = "\n") { it.relativeTo(project.projectDir).path }
            throw GradleException("Java sources are not allowed in this project. Found:\n" + list)
        }
    }
}

// Ensure the check runs before building
tasks.matching { it.name == "preBuild" }.configureEach {
    dependsOn("failIfJavaSources")
}