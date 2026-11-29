package com.fieldix.app.licensing

import android.content.Context
import android.util.Base64
import android.provider.Settings
import java.security.MessageDigest
import org.json.JSONObject
import java.security.KeyFactory
import java.security.Signature
import java.security.spec.X509EncodedKeySpec
import java.util.UUID

data class LicenseStatus(
    val isValid: Boolean,
    val licenseId: String = "",
    val edition: String = "",
    val expiresAt: Long = 0L,
    val message: String,
    val isTrial: Boolean = false,
    val trialEndsAt: Long = 0L,
    val canCollect: Boolean = false
)

object LicenseManager {
    private const val PREFS = "fieldix_license"
    private const val LICENSE_KEY = "signed_license"
    private const val DEVICE_KEY = "installation_device_id"
    private const val TRIAL_START_KEY = "trial_started_at"
    private const val TRIAL_DAYS = 14L
    private const val DAY_MS = 24L * 60L * 60L * 1000L

    // Public verification key only. Never include the private signing key in the APK or repository.
    private const val PUBLIC_KEY_PEM = """
-----BEGIN PUBLIC KEY-----\nREPLACE_WITH_SIGNING_PUBLIC_KEY\n-----END PUBLIC KEY-----
    """

    fun getDeviceId(context: Context): String {
        val androidId = Settings.Secure.getString(
            context.contentResolver,
            Settings.Secure.ANDROID_ID
        ).orEmpty()
        val source = if (androidId.isNotBlank()) {
            "${context.packageName}:$androidId"
        } else {
            val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            prefs.getString(DEVICE_KEY, null) ?: UUID.randomUUID().toString().also {
                prefs.edit().putString(DEVICE_KEY, it).apply()
            }
        }
        val digest = MessageDigest.getInstance("SHA-256")
            .digest(source.toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it.toInt() and 0xff) }
    }

    fun activate(context: Context, rawCode: String): String? {
        val code = rawCode.trim()
        val verified = verify(context, code)
        if (verified != null) {
            context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .edit().putString(LICENSE_KEY, code).apply()
            return null
        }
        return "کد لایسنس معتبر نیست، برای این دستگاه صادر نشده یا اعتبار آن پایان یافته است."
    }

    fun getStatus(context: Context): LicenseStatus {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val now = System.currentTimeMillis()
        var trialStart = prefs.getLong(TRIAL_START_KEY, 0L)
        if (trialStart <= 0L) {
            trialStart = now
            prefs.edit().putLong(TRIAL_START_KEY, trialStart).apply()
        }

        val code = prefs.getString(LICENSE_KEY, null)
        if (!code.isNullOrBlank()) {
            val payload = verify(context, code)
            if (payload != null) {
                return LicenseStatus(
                    isValid = true,
                    licenseId = payload.optString("licenseId"),
                    edition = payload.optString("edition", "Standard"),
                    expiresAt = payload.optLong("expiresAt", 0L),
                    message = "لایسنس با موفقیت تأیید شده است.",
                    canCollect = true
                )
            }
        }

        val trialEnd = trialStart + TRIAL_DAYS * DAY_MS
        if (now < trialEnd) {
            val remaining = ((trialEnd - now) / DAY_MS) + 1L
            return LicenseStatus(
                isValid = false,
                message = "نسخه آزمایشی فعال است؛ $remaining روز تا پایان دوره باقی مانده است.",
                isTrial = true,
                trialEndsAt = trialEnd,
                canCollect = true
            )
        }

        return LicenseStatus(
            isValid = false,
            message = "دوره آزمایشی ۱۴ روزه پایان یافته است. برای ادامه برداشت، لایسنس را فعال کنید. اطلاعات قبلی و خروجی Excel همچنان در دسترس هستند.",
            trialEndsAt = trialEnd,
            canCollect = false
        )
    }

    private fun verify(context: Context, code: String): JSONObject? {
        return try {
            val parts = code.split(".")
            if (parts.size != 2) return null
            val payloadBytes = Base64.decode(parts[0], Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING)
            val signatureBytes = Base64.decode(parts[1], Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING)
            val keyBytes = Base64.decode(
                PUBLIC_KEY_PEM.replace("-----BEGIN PUBLIC KEY-----", "")
                    .replace("-----END PUBLIC KEY-----", "").filterNot { it.isWhitespace() },
                Base64.DEFAULT
            )
            val publicKey = KeyFactory.getInstance("RSA").generatePublic(X509EncodedKeySpec(keyBytes))
            val verifier = Signature.getInstance("SHA256withRSA")
            verifier.initVerify(publicKey)
            verifier.update(parts[0].toByteArray(Charsets.US_ASCII))
            if (!verifier.verify(signatureBytes)) return null

            val payload = JSONObject(String(payloadBytes, Charsets.UTF_8))
            if (payload.optString("product") != "FIELDIX") return null
            if (payload.optString("deviceId") != getDeviceId(context)) return null
            val expiresAt = payload.optLong("expiresAt", -1L)
            if (expiresAt < 0L) return null
            if (expiresAt != 0L && System.currentTimeMillis() > expiresAt) return null
            if (payload.optString("licenseId").isBlank()) return null
            payload
        } catch (_: Exception) {
            null
        }
    }
}
