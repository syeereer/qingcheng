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
val foodIconSourceDir = layout.buildDirectory.dir("generated/foodIconResources").get().asFile
val foodIconNames = listOf(
    "basket",
    "cupcake",
    "bubble-tea",
    "beverage-box",
    "beer-mug",
    "wine-glass",
    "teapot",
    "egg",
    "glass-of-milk",
    "avocado",
    "butter",
    "leafy-green",
    "brown-mushroom",
    "pot-of-food",
    "takeout-box",
    "steaming-bowl",
    "shallow-pan-of-food",
    "stuffed-flatbread",
    "curry-rice",
    "hamburger",
    "poultry-leg",
    "bacon",
    "hot-dog",
    "lobster",
    "fried-shrimp",
    "shrimp",
    "fish-cake-with-swirl",
    "squid",
    "crab",
    "oyster",
    "blowfish",
    "fish",
    "meat-on-bone",
    "cut-of-meat",
    "dumpling",
    "flatbread",
    "sushi",
    "bento-box",
    "bowl-with-spoon",
    "beans",
    "cup-with-straw",
    "hot-beverage",
    "teacup-without-handle",
    "cheese-wedge",
    "honey-pot",
    "cooking",
    "salt",
    "jar",
    "hot-pepper",
    "bell-pepper",
    "broccoli",
    "tomato",
    "carrot",
    "cucumber",
    "onion",
    "garlic",
    "eggplant",
    "pea-pod",
    "ear-of-corn",
    "roasted-sweet-potato",
    "potato",
    "lemon",
    "grapes",
    "watermelon",
    "melon",
    "chestnut",
    "peanuts",
    "cherries",
    "strawberry",
    "blueberries",
    "peach",
    "green-apple",
    "red-apple",
    "banana",
    "tangerine",
    "pineapple",
    "mango",
    "kiwi-fruit",
    "pear",
    "coconut",
    "baguette-bread",
    "bread",
    "rice-ball",
    "rice-cracker",
    "sheaf-of-rice",
    "spaghetti",
    "cooked-rice",
    "canned-food",
    "cookie",
    "popcorn",
    "chocolate-bar",
    "candy",
    "soft-ice-cream",
    "ice-cream",
    "waffle",
)

fun foodIconFolder(iconName: String): String =
    iconName.split("-").mapIndexed { index, part ->
        if (index == 0) part.replaceFirstChar { it.uppercase() } else part
    }.joinToString(" ")

val foodIconUrls = foodIconNames.associate { iconName ->
    val fileStem = iconName.replace('-', '_')
    "food_$fileStem.png" to "${foodIconFolder(iconName)}/3D/${fileStem}_3d.png"
}

val downloadFoodIcons by tasks.registering {
    outputs.dir(foodIconDir)
    outputs.dir(foodIconSourceDir)
    doLast {
        val targetDir = foodIconDir.resolve("drawable-nodpi")
        targetDir.mkdirs()
        val expectedFiles = foodIconUrls.keys
        targetDir.listFiles()
            ?.filter { it.isFile && it.name !in expectedFiles }
            ?.forEach { it.delete() }
        val proxy = System.getenv("FOOD_ICON_PROXY")
            ?.takeIf(String::isNotBlank)
            ?.let { URI.create(it) }
            ?.let { Proxy(Proxy.Type.HTTP, InetSocketAddress(it.host, it.port)) }
        foodIconUrls.entries.parallelStream().forEach { (fileName, assetPath) ->
            val target = targetDir.resolve(fileName)
            if (!target.exists() || target.length() == 0L) {
                var downloaded = false
                var attempt = 0
                var lastFailure: Throwable? = null
                while (!downloaded && attempt < 3) {
                    attempt += 1
                    downloaded = runCatching {
                        val url = URI.create(
                            "https://raw.githubusercontent.com/microsoft/fluentui-emoji/main/assets/${assetPath.replace(" ", "%20")}",
                        ).toURL()
                        val connection = if (proxy == null) url.openConnection() else url.openConnection(proxy)
                        connection.connectTimeout = 30_000
                        connection.readTimeout = 60_000
                        connection.getInputStream().use { input ->
                            target.outputStream().use(input::copyTo)
                        }
                    }.onFailure {
                        lastFailure = it
                        target.delete()
                    }.isSuccess
                }
                if (!downloaded) error("无法下载食材图标 $fileName：${lastFailure?.message}")
            }
        }
        val sourcePackageDir = foodIconSourceDir.resolve("com/qingcheng/app/ui/screens")
        sourcePackageDir.mkdirs()
        sourcePackageDir.resolve("FoodIconResources.kt").writeText(
            buildString {
                appendLine("package com.qingcheng.app.ui.screens")
                appendLine()
                appendLine("import com.qingcheng.app.R")
                appendLine()
                appendLine("internal val foodIconResources = mapOf(")
                foodIconNames.forEach { iconName ->
                    val resourceName = "food_${iconName.replace('-', '_')}"
                    appendLine("    \"$iconName\" to R.drawable.$resourceName,")
                }
                appendLine(")")
            },
        )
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
        versionCode = providers.gradleProperty("appVersionCode").getOrElse("8").toInt()
        versionName = providers.gradleProperty("appVersionName").getOrElse("0.2.3")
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
        getByName("main").java.srcDir(foodIconSourceDir)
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
