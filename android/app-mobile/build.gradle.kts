import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.gradle.api.tasks.Exec

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
}

val prepareSoundFonts by tasks.registering(Exec::class) {
    val scriptFile = rootProject.file("scripts/prepare-soundfonts.py")
    val pythonCommand = if (System.getProperty("os.name").startsWith("Windows", ignoreCase = true)) {
        listOf("py", "-3")
    } else {
        listOf("python3")
    }

    commandLine(pythonCommand + scriptFile.absolutePath)
    workingDir(rootProject.projectDir)
}

tasks.matching { it.name == "preBuild" }.configureEach {
    dependsOn(prepareSoundFonts)
}

android {
    namespace = "ir.scorika.app"
    compileSdk = 36
    ndkVersion = "30.0.16248370"
    ndkPath = "L:/Software/Android/android-ndk-r30"

    defaultConfig {
        applicationId = "ir.scorika.app"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"
    }

    bundle {
        // The language is switched inside the app, so every download needs all languages.
        language {
            enableSplit = false
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        viewBinding = true
    }

    externalNativeBuild {
        cmake {
            path = file("src/main/cpp/CMakeLists.txt")
            version = "3.22.1"
        }
    }

    packaging {
        jniLibs {
            // FluidSynth ships multiple .so; keep the first if duplicates appear.
            pickFirsts += listOf("**/libc++_shared.so", "**/liboboe.so")
        }
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
    }
}

dependencies {
    implementation(project(":core"))

    testImplementation(libs.junit)

    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.constraintlayout)
    implementation(libs.androidx.activity.ktx)
    implementation(libs.material)
    implementation(libs.androidx.fragment.ktx)
    implementation(libs.androidx.recyclerview)
    implementation(libs.androidx.viewpager2)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    // Mobile playback stack: keep every Media3 artifact on the same stable version.
    implementation(libs.androidx.media3.exoplayer.mobile)
    implementation(libs.androidx.media3.ui.mobile)
    implementation(libs.androidx.media3.exoplayer.hls.mobile)
    implementation(libs.androidx.media3.session.mobile)
    implementation(libs.glide)
    implementation(libs.glide.transform)
    implementation(libs.androidsvg)
    implementation(libs.androidx.palette)

    // Real SF2 synthesis for instruments (CPiano, future multi-channel scores)
    implementation(libs.fluidsynth.kmp)
}
