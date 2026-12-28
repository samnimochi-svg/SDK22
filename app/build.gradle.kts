import com.google.gms.googleservices.GoogleServicesPlugin.MissingGoogleServicesStrategy
import java.io.ByteArrayInputStream
import java.io.File
import java.security.KeyStore
import java.security.MessageDigest
import java.util.Base64

plugins {
  alias(libs.plugins.android.application)
  alias(libs.plugins.kotlin.compose)
  alias(libs.plugins.google.devtools.ksp)
  alias(libs.plugins.roborazzi)
  alias(libs.plugins.secrets)
  alias(libs.plugins.google.services)
}

fun toHexLower(bytes: ByteArray): String = bytes.joinToString("") { "%02x".format(it) }

fun xorObfuscate(plainBytes: ByteArray, salt: String): Pair<String, String> {
  val md = MessageDigest.getInstance("SHA-256")
  val seed = md.digest((salt + ":" + toHexLower(plainBytes)).toByteArray(Charsets.UTF_8))
  val mask = ByteArray(plainBytes.size) { i ->
    if (i < seed.size) seed[i] else md.digest(byteArrayOf(seed[i % seed.size], i.toByte()))[0]
  }
  val masked = ByteArray(plainBytes.size) { i -> (plainBytes[i].toInt() xor mask[i].toInt()).toByte() }
  return toHexLower(masked) to toHexLower(mask)
}

fun extractCertSha256Bytes(
  storeFile: File?,
  storePassword: String?,
  keyAlias: String?,
  base64Fallback: File? = null
): ByteArray? {
  val rawBytes: ByteArray = when {
    storeFile != null && storeFile.exists() -> storeFile.readBytes()
    base64Fallback != null && base64Fallback.exists() ->
      Base64.getDecoder().decode(base64Fallback.readText().replace("\\s".toRegex(), ""))
    else -> return null
  }
  val passwordChars = storePassword?.toCharArray()
  for (type in listOf("PKCS12", "JKS", KeyStore.getDefaultType())) {
    try {
      val ks = KeyStore.getInstance(type)
      ks.load(ByteArrayInputStream(rawBytes), passwordChars)
      val resolvedAlias = keyAlias?.takeIf { ks.containsAlias(it) }
        ?: ks.aliases().toList().firstOrNull { ks.isKeyEntry(it) || ks.isCertificateEntry(it) }
        ?: continue
      val cert = ks.getCertificate(resolvedAlias) ?: continue
      return MessageDigest.getInstance("SHA-256").digest(cert.encoded)
    } catch (_: Exception) {}
  }
  return null
}

android {
  namespace = "com.example"
  compileSdk { version = release(36) { minorApiLevel = 1 } }

  defaultConfig {
    applicationId = "com.aistudio.apksideloader.vskqz"
    minSdk = 24
    targetSdk = 36
    versionCode = 1
    versionName = "1.0"

    testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

    val (pkgA, pkgB) = xorObfuscate(
      (applicationId ?: "").toByteArray(Charsets.UTF_8),
      "SDK22_PKG_GUARD_V1"
    )
    buildConfigField("String", "EXPECTED_PKG_A", "\"$pkgA\"")
    buildConfigField("String", "EXPECTED_PKG_B", "\"$pkgB\"")
  }

  signingConfigs {
    create("debugConfig") {
      storeFile = file("${rootDir}/debug.keystore")
      storePassword = "android"
      keyAlias = "androiddebugkey"
      keyPassword = "android"
    }
    val releaseKeystoreEnv = System.getenv("KEYSTORE_PATH")
    val releaseKeystoreFile = releaseKeystoreEnv?.let { file(it) } ?: file("${rootDir}/my-upload-key.jks")
    if (releaseKeystoreFile.exists()) {
      create("release") {
        storeFile = releaseKeystoreFile
        storePassword = System.getenv("STORE_PASSWORD")
        keyAlias = System.getenv("KEY_ALIAS") ?: "upload"
        keyPassword = System.getenv("KEY_PASSWORD")
      }
    }
  }

  buildTypes {
    release {
      isCrunchPngs = false
      isMinifyEnabled = true
      isShrinkResources = true
      proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
      val releaseConfig = signingConfigs.findByName("release")
      if (releaseConfig != null) {
        signingConfig = releaseConfig
      } else {
        // Fallback to debugConfig so "Build APK" works cleanly in Android Studio without requiring a pre-existing keystore
        signingConfig = signingConfigs.getByName("debugConfig")
      }

      // Compute expected signing certificate SHA-256 at build time (supports Generate Signed APK, release keystore, or debugConfig)
      val injectedStorePath = providers.gradleProperty("android.injected.signing.store.file").orNull
      val injectedStorePass = providers.gradleProperty("android.injected.signing.store.password").orNull
      val injectedKeyAlias = providers.gradleProperty("android.injected.signing.key.alias").orNull
      val envCertSha256 = providers.environmentVariable("RELEASE_CERT_SHA256").orNull
        ?.replace(":", "")?.trim()?.takeIf { it.length == 64 }

      val certSha256Bytes: ByteArray? = when {
        envCertSha256 != null -> envCertSha256.chunked(2).map { it.toInt(16).toByte() }.toByteArray()
        injectedStorePath != null -> extractCertSha256Bytes(
          file(injectedStorePath),
          injectedStorePass,
          injectedKeyAlias
        )
        releaseConfig != null -> extractCertSha256Bytes(
          releaseConfig.storeFile,
          releaseConfig.storePassword,
          releaseConfig.keyAlias
        )
        else -> {
          val debugCfg = signingConfigs.getByName("debugConfig")
          extractCertSha256Bytes(
            debugCfg.storeFile,
            debugCfg.storePassword,
            debugCfg.keyAlias,
            file("${rootDir}/debug.keystore.base64")
          )
        }
      }

      if (certSha256Bytes != null && certSha256Bytes.size == 32) {
        val (sigA, sigB) = xorObfuscate(certSha256Bytes, "SDK22_SIG_GUARD_V1")
        buildConfigField("String", "EXPECTED_SIG_A", "\"$sigA\"")
        buildConfigField("String", "EXPECTED_SIG_B", "\"$sigB\"")
      } else {
        buildConfigField("String", "EXPECTED_SIG_A", "\"\"")
        buildConfigField("String", "EXPECTED_SIG_B", "\"\"")
      }
    }
    debug {
      signingConfig = signingConfigs.getByName("debugConfig")
      buildConfigField("String", "EXPECTED_SIG_A", "\"\"")
      buildConfigField("String", "EXPECTED_SIG_B", "\"\"")
    }
  }
  compileOptions {
    sourceCompatibility = JavaVersion.VERSION_11
    targetCompatibility = JavaVersion.VERSION_11
  }
  buildFeatures {
    compose = true
    buildConfig = true
  }
  testOptions { unitTests { isIncludeAndroidResources = true } }
  dependenciesInfo {
    includeInApk = false
    includeInBundle = true
  }
  packaging {
    resources {
      excludes += setOf(
        "META-INF/version-control-info.textproto",
        "META-INF/LICENSE*",
        "META-INF/NOTICE*"
      )
    }
  }
}

// Configure the Secrets Gradle Plugin to use .env and .env.example files
// to match the convention used in Web projects.
secrets {
  propertiesFileName = ".env"
  defaultPropertiesFileName = ".env.example"
  ignoreList.add("FIREBASE_APPCHECK_DEBUG_TOKEN")
}

googleServices { missingGoogleServicesStrategy = MissingGoogleServicesStrategy.WARN }

// Some unused dependencies are commented out below instead of being removed.
// This makes it easy to add them back in the future if needed.
dependencies {
  implementation(platform(libs.androidx.compose.bom))
  // implementation(platform(libs.firebase.bom))
  // implementation(libs.accompanist.permissions)
  implementation(libs.androidx.activity.compose)
  // implementation(libs.androidx.camera.camera2)
  // implementation(libs.androidx.camera.core)
  // implementation(libs.androidx.camera.lifecycle)
  // implementation(libs.androidx.camera.view)
  implementation(libs.androidx.compose.material.icons.core)
  implementation(libs.androidx.compose.material.icons.extended)
  implementation(libs.androidx.compose.material3)
  implementation(libs.androidx.compose.ui)
  implementation(libs.androidx.compose.ui.graphics)
  implementation(libs.androidx.compose.ui.tooling.preview)
  implementation(libs.androidx.core.ktx)
  implementation(libs.libadb.android)
  implementation(libs.sun.security.android)
  implementation(libs.conscrypt.android)
  // implementation(libs.androidx.datastore.preferences)
  implementation(libs.androidx.lifecycle.runtime.compose)
  implementation(libs.androidx.lifecycle.runtime.ktx)
  implementation(libs.androidx.lifecycle.viewmodel.compose)
  // implementation(libs.androidx.navigation.compose)
  // implementation(libs.androidx.room.ktx)
  // implementation(libs.androidx.room.runtime)
  // implementation(libs.coil.compose)
  // implementation(libs.converter.moshi)
  // implementation(libs.firebase.ai)
  // Uncomment to use Firestore:
  // implementation(libs.firebase.firestore)

  // Uncomment ALL FOUR of the following dependencies together to use Firebase Auth and Google
  // Sign-In via Credential Manager:
  // implementation(libs.firebase.auth)
  // implementation(libs.androidx.credentials)
  // implementation(libs.androidx.credentials.play.services)
  // implementation(libs.googleid)
  // implementation(libs.firebase.appcheck.recaptcha)
  // implementation(libs.firebase.appcheck.debug)
  implementation(libs.kotlinx.coroutines.android)
  implementation(libs.kotlinx.coroutines.core)
  // implementation(libs.logging.interceptor)
  // implementation(libs.moshi.kotlin)
  // implementation(libs.okhttp)
  // implementation(libs.play.services.location)
  // implementation(libs.retrofit)
  testImplementation(libs.androidx.compose.ui.test.junit4)
  testImplementation(libs.androidx.core)
  testImplementation(libs.androidx.junit)
  testImplementation(libs.junit)
  testImplementation(libs.kotlinx.coroutines.test)
  testImplementation(libs.robolectric)
  testImplementation("org.conscrypt:conscrypt-openjdk-uber:2.5.2")
  testImplementation(libs.roborazzi)
  testImplementation(libs.roborazzi.compose)
  testImplementation(libs.roborazzi.junit.rule)
  androidTestImplementation(platform(libs.androidx.compose.bom))
  androidTestImplementation(libs.androidx.compose.ui.test.junit4)
  androidTestImplementation(libs.androidx.espresso.core)
  androidTestImplementation(libs.androidx.junit)
  androidTestImplementation(libs.androidx.runner)
  debugImplementation(libs.androidx.compose.ui.test.manifest)
  debugImplementation(libs.androidx.compose.ui.tooling)
  // "ksp"(libs.androidx.room.compiler)
  // "ksp"(libs.moshi.kotlin.codegen)
}
