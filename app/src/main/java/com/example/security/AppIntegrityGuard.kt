package com.example.security

import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.os.Build
import android.os.Debug
import com.example.BuildConfig
import java.security.MessageDigest

data class IntegrityStatus(
    val isValid: Boolean,
    val reason: String? = null
)

object AppIntegrityGuard {

    fun verify(context: Context): IntegrityStatus {
        val expectedPkg = xorDecodeHex(BuildConfig.EXPECTED_PKG_A, BuildConfig.EXPECTED_PKG_B)
            ?.let { String(it, Charsets.UTF_8) }
            ?: BuildConfig.APPLICATION_ID

        // 1. Package name / applicationId tamper check
        if (context.packageName != expectedPkg || context.applicationInfo.packageName != expectedPkg) {
            return IntegrityStatus(false, "PKG_MISMATCH")
        }

        // Release-only checks (eliminated in debug builds; enforced in obfuscated release builds)
        if (BuildConfig.DEBUG) {
            return IntegrityStatus(true)
        }

        // 2. Manifest debuggable="true" injection check (common after apktool rebuild)
        if ((context.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0) {
            return IntegrityStatus(false, "DEBUGGABLE_FLAG")
        }

        // 3. Active debugger attachment check
        if (Debug.isDebuggerConnected() || Debug.waitingForDebugger()) {
            return IntegrityStatus(false, "DEBUGGER_ATTACHED")
        }

        // 4. Signing certificate SHA-256 verification (anti-repackaging / anti-resigning)
        val expectedSigBytes = xorDecodeHex(BuildConfig.EXPECTED_SIG_A, BuildConfig.EXPECTED_SIG_B)
        if (expectedSigBytes != null && expectedSigBytes.size == 32) {
            val expectedHex = expectedSigBytes.toHexLower()
            val actualDigests = getAppSigningSha256List(context)
            if (actualDigests.isEmpty() || !actualDigests.any { it.equals(expectedHex, ignoreCase = true) }) {
                return IntegrityStatus(false, "SIGNATURE_MISMATCH")
            }
        }

        return IntegrityStatus(true)
    }

    internal fun xorDecodeHex(hexA: String, hexB: String): ByteArray? {
        if (hexA.isEmpty() || hexB.isEmpty() || hexA.length != hexB.length || hexA.length % 2 != 0) {
            return null
        }
        return try {
            val bytesA = hexToBytes(hexA)
            val bytesB = hexToBytes(hexB)
            ByteArray(bytesA.size) { i -> (bytesA[i].toInt() xor bytesB[i].toInt()).toByte() }
        } catch (_: Exception) {
            null
        }
    }

    internal fun getAppSigningSha256List(context: Context): List<String> {
        return try {
            val pm = context.packageManager
            val pkgInfo: PackageInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                pm.getPackageInfo(context.packageName, PackageManager.GET_SIGNING_CERTIFICATES)
            } else {
                @Suppress("DEPRECATION")
                pm.getPackageInfo(context.packageName, PackageManager.GET_SIGNATURES)
            }
            val signatures = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                pkgInfo.signingInfo?.apkContentsSigners
                    ?: pkgInfo.signingInfo?.signingCertificateHistory
                    ?: @Suppress("DEPRECATION") pkgInfo.signatures
            } else {
                @Suppress("DEPRECATION")
                pkgInfo.signatures
            } ?: return emptyList()

            val md = MessageDigest.getInstance("SHA-256")
            signatures.map { sig ->
                md.reset()
                md.digest(sig.toByteArray()).toHexLower()
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun hexToBytes(hex: String): ByteArray {
        val len = hex.length
        val out = ByteArray(len / 2)
        for (i in 0 until len step 2) {
            val hi = Character.digit(hex[i], 16)
            val lo = Character.digit(hex[i + 1], 16)
            if (hi == -1 || lo == -1) throw IllegalArgumentException("Invalid hex")
            out[i / 2] = ((hi shl 4) + lo).toByte()
        }
        return out
    }

    private fun ByteArray.toHexLower(): String = joinToString("") { "%02x".format(it) }
}
