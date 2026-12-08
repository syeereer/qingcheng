import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import java.net.URI
import java.net.Proxy
import java.net.InetSocketAddress
import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.ksp)
}

val keystorePropertiesFile = rootProject.file("keystore.properties")
val keystoreProperties = Properties().apply {
    if (keystorePropertiesFile.exists()) {
        keystorePropertiesFile.inputStream().use(::load)
    }
}

val foodIconDir = layout.buildDirectory.dir("generated/foodIcons").get().asFile
val foodIconUrls = mapOf(
    "food_egg.png" to "Egg/3D/egg_3d.png",
    "food_poultry.png" to "Poultry leg/3D/poultry_leg_3d.png",
    "food_meat.png" to "Cut of meat/3D/cut_of_meat_3d.png",
    "food_fish.png" to "Fish/3D/fish_3d.png",
    "food_shrimp.png" to "Shrimp/3D/shrimp_3d.png",
    "food_broccoli.png" to "Broccoli/3D/broccoli_3d.png",
    "food_leafy_green.png" to "Leafy green/3D/leafy_green_3d.png",
    "food_tomato.png" to "Tomato/3D/tomato_3d.png",
    "food_rice.png" to "Cooked rice/3D/cooked_rice_3d.png",
    "food_noodles.png" to "Spaghetti/3D/spaghetti_3d.png",
    "food_bread.png" to "Bread/3D/bread_3d.png",
    "food_milk.png" to "Glass of milk/3D/glass_of_milk_3d.png",
    "food_apple.png" to "Red apple/3D/red_apple_3d.png",
    "food_banana.png" to "Banana/3D/banana_3d.png",
    "food_grapes.png" to "Grapes/3D/grapes_3d.png",
    "food_watermelon.png" to "Watermelon/3D/watermelon_3d.png",
    "food_carrot.png" to "Carrot/3D/carrot_3d.png",
    "food_corn.png" to "Ear of corn/3D/ear_of_corn_3d.png",
    "food_mushroom.png" to "Brown mushroom/3D/brown_mushroom_3d.png",
    "food_canned.png" to "Canned food/3D/canned_food_3d.png",
)

val downloadFoodIcons by tasks.registering {
    outputs.dir(foodIconDir)
    doLast {
        val targetDir = foodIconDir.resolve("drawable-nodpi")
        targetDir.mkdirs()
        val proxy = System.getenv("FOOD_ICON_PROXY")
            ?.takeIf(String::isNotBlank)
            ?.let { URI.create(it) }
            ?.let { Proxy(Proxy.Type.HTTP, InetSocketAddress(it.host, it.port)) }
        foodIconUrls.forEach { (fileName, assetPath) ->
            val target = targetDir.resolve(fileName)
            if (!target.exists() || target.length() == 0L) {
                val url = URI.create(
                    "https://raw.githubusercontent.com/microsoft/fluentui-emoji/main/assets/${assetPath.replace(" ", "%20")}",
                ).toURL()
                val connection = if (proxy == null) url.openConnection() else url.openConnection(proxy)
                connection.connectTimeout = 30_000
                connection.readTimeout = 60_000
                connection.getInputStream().use { input ->
                    target.outputStream().use(input::copyTo)
                }
            }
        }
    }
}

android {
    namespace = "com.qingcheng.app"
    // compileSdk 36 is required by androidx.health.connect:connect-client:1.1.0.
    compileSdk = 36

    defaultConfig {
        applicationId = "com.qingcheng.app"
        minSdk = 34
        targetSdk = 36
        versionCode = providers.gradleProperty("appVersionCode").getOrElse("4").toInt()
        versionName = providers.gradleProperty("appVersionName").getOrElse("0.1.3")
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    signingConfigs {
        if (keystorePropertiesFile.exists()) {
            create("release") {
                storeFile = file(requireNotNull(keystoreProperties.getProperty("storeFile")))
                storePassword = requireNotNull(keystoreProperties.getProperty("storePassword"))
                keyAlias = requireNotNull(keystoreProperties.getProperty("keyAlias"))
                keyPassword = requireNotNull(keystoreProperties.getProperty("keyPassword"))
            }
        }
    }

    buildTypes {
        debug {
            applicationIdSuffix = ".debug"
            versionNameSuffix = "-debug"
            if (keystorePropertiesFile.exists()) {
                signingConfig = signingConfigs.getByName("release")
            }
        }
        release {
            isMinifyEnabled = false
            if (keystorePropertiesFile.exists()) {
                signingConfig = signingConfigs.getByName("release")
            }
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    sourceSets {
        getByName("main").res.srcDir(foodIconDir)
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

tasks.named("preBuild").configure {
    dependsOn(downloadFoodIcons)
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons.core)
    implementation(libs.androidx.compose.material.icons.extended)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.viewmodel.ktx)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)
    implementation(libs.androidx.datastore.preferences)
    implementation(libs.androidx.health.connect)
    implementation(libs.androidx.work.runtime.ktx)
    implementation(libs.okhttp)
    implementation(libs.kotlinx.serialization.json)

    debugImplementation(libs.androidx.compose.ui.tooling)

    testImplementation(libs.junit4)
    testImplementation(libs.mockwebserver)

    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
}
