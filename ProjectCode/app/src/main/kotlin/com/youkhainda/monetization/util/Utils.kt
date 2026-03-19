package com.youkhainda.monetization.util

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Build
import timber.log.Timber
import java.text.NumberFormat
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.*

// ==================== Validators ====================

object Validators {
    
    fun isValidEmail(email: String): Boolean {
        return android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()
    }

    fun isValidPassword(password: String): Boolean {
        // At least 8 characters, 1 uppercase, 1 lowercase, 1 digit
        return password.length >= 8 &&
                password.any { it.isUpperCase() } &&
                password.any { it.isLowerCase() } &&
                password.any { it.isDigit() }
    }

    fun isValidPhoneNumber(phoneNumber: String): Boolean {
        return android.util.Patterns.PHONE.matcher(phoneNumber).matches()
    }

    fun isValidCryptoAddress(address: String, type: String): Boolean {
        return when (type.uppercase()) {
            "BITCOIN" -> address.matches(Regex("^[13][a-km-zA-HJ-NP-Z1-9]{25,34}$|^bc1[a-z0-9]{39,59}$"))
            "ETHEREUM" -> address.matches(Regex("^0x[a-fA-F0-9]{40}$"))
            else -> false
        }
    }

    fun isValidPaypalEmail(email: String): Boolean {
        return isValidEmail(email)
    }
}

// ==================== Formatters ====================

object Formatters {
    
    fun formatCurrency(amount: Double, currency: String = "USD"): String {
        val format = NumberFormat.getCurrencyInstance(Locale.US)
        return format.format(amount)
    }

    fun formatPercentage(value: Double, decimals: Int = 2): String {
        return String.format("%.${decimals}f%%", value)
    }

    fun formatNumber(number: Long): String {
        return String.format("%,d", number)
    }

    fun formatDateTime(timestamp: Long): String {
        val formatter = DateTimeFormatter.ofPattern("MMM dd, yyyy HH:mm")
        val dateTime = LocalDateTime.ofEpochSecond(timestamp / 1000, 0, java.time.ZoneOffset.UTC)
        return formatter.format(dateTime)
    }

    fun formatDate(timestamp: Long): String {
        val formatter = DateTimeFormatter.ofPattern("MMM dd, yyyy")
        val dateTime = LocalDateTime.ofEpochSecond(timestamp / 1000, 0, java.time.ZoneOffset.UTC)
        return formatter.format(dateTime)
    }

    fun formatTime(timestamp: Long): String {
        val formatter = DateTimeFormatter.ofPattern("HH:mm:ss")
        val dateTime = LocalDateTime.ofEpochSecond(timestamp / 1000, 0, java.time.ZoneOffset.UTC)
        return formatter.format(dateTime)
    }

    fun formatDuration(durationMs: Long): String {
        val seconds = durationMs / 1000
        val minutes = seconds / 60
        val hours = minutes / 60

        return when {
            hours > 0 -> String.format("%dh %dm", hours, minutes % 60)
            minutes > 0 -> String.format("%dm %ds", minutes, seconds % 60)
            else -> String.format("%ds", seconds)
        }
    }

    fun formatEarningsRate(ratePerHour: Double): String {
        return String.format("$${"%.2f"}/hour", ratePerHour)
    }

    fun formatFileSize(bytes: Long): String {
        if (bytes <= 0) return "0 B"
        val k = 1024
        val sizes = arrayOf("B", "KB", "MB", "GB", "TB")
        val i = (Math.log(bytes.toDouble()) / Math.log(k.toDouble())).toInt()
        return String.format("%.2f %s", bytes / Math.pow(k.toDouble(), i.toDouble()), sizes[i])
    }
}

// ==================== Network Utilities ====================

object NetworkUtils {
    
    fun isNetworkAvailable(context: Context): Boolean {
        val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) 
            as? ConnectivityManager ?: return false

        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            val activeNetwork = connectivityManager.activeNetwork ?: return false
            val capabilities = connectivityManager.getNetworkCapabilities(activeNetwork) ?: return false
            
            capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
            capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) ||
            capabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)
        } else {
            @Suppress("DEPRECATION")
            val networkInfo = connectivityManager.activeNetworkInfo
            networkInfo != null && networkInfo.isConnectedOrConnecting
        }
    }

    fun isWifiAvailable(context: Context): Boolean {
        val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) 
            as? ConnectivityManager ?: return false

        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            val activeNetwork = connectivityManager.activeNetwork ?: return false
            val capabilities = connectivityManager.getNetworkCapabilities(activeNetwork) ?: return false
            
            capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)
        } else {
            @Suppress("DEPRECATION")
            val networkInfo = connectivityManager.activeNetworkInfo
            networkInfo?.type == ConnectivityManager.TYPE_WIFI && networkInfo.isConnectedOrConnecting
        }
    }

    fun isDataMeringAvailable(context: Context): Boolean {
        val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) 
            as? ConnectivityManager ?: return false

        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            val activeNetwork = connectivityManager.activeNetwork ?: return false
            val capabilities = connectivityManager.getNetworkCapabilities(activeNetwork) ?: return false
            
            capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)
        } else {
            @Suppress("DEPRECATION")
            val networkInfo = connectivityManager.activeNetworkInfo
            networkInfo?.type == ConnectivityManager.TYPE_MOBILE && networkInfo.isConnectedOrConnecting
        }
    }
}

// ==================== Extension Functions ====================

fun Double.toCurrency(): String = Formatters.formatCurrency(this)

fun Long.toFormattedDate(): String = Formatters.formatDate(this)

fun Long.toFormattedDateTime(): String = Formatters.formatDateTime(this)

fun Long.toFormattedDuration(): String = Formatters.formatDuration(this)

fun String.isValidEmail(): Boolean = Validators.isValidEmail(this)

fun String.isValidPassword(): Boolean = Validators.isValidPassword(this)

fun String.isValidPhoneNumber(): Boolean = Validators.isValidPhoneNumber(this)

fun <T> Result<T>.getOrNull(): T? = getOrNull()

fun <T> Result<T>.getOrThrow(): T = getOrThrow()

fun <T> Result<T>.onSuccess(block: (T) -> Unit): Result<T> {
    return apply {
        getOrNull()?.let { block(it) }
    }
}

fun <T> Result<T>.onFailure(block: (Throwable) -> Unit): Result<T> {
    return apply {
        exceptionOrNull()?.let { block(it) }
    }
}

// ==================== Device Info ====================

object DeviceInfo {
    
    fun getDeviceId(context: Context): String {
        return try {
            android.provider.Settings.Secure.getString(
                context.contentResolver,
                android.provider.Settings.Secure.ANDROID_ID
            ) ?: "unknown"
        } catch (e: Exception) {
            Timber.e(e, "Error getting device ID")
            "unknown"
        }
    }

    fun getDeviceName(): String {
        return "${Build.MANUFACTURER} ${Build.MODEL}"
    }

    fun getAndroidVersion(): Int = Build.VERSION.SDK_INT

    fun getAndroidVersionName(): String = Build.VERSION.RELEASE
}

// ==================== Random ID Generator ====================

object IdGenerator {
    
    fun generateId(prefix: String = ""): String {
        val uuid = UUID.randomUUID().toString().replace("-", "")
        return if (prefix.isNotEmpty()) {
            "${prefix}_${uuid}"
        } else {
            uuid
        }
    }

    fun generateTransactionId(): String = generateId("txn")

    fun generateTaskId(): String = generateId("tsk")

    fun generatePayoutId(): String = generateId("pyt")

    fun generateLootBoxId(): String = generateId("loot")

    fun generateReferralId(): String = generateId("ref")
}

// ==================== Retry Helper ====================

suspend fun <T> retryIO(
    times: Int = 3,
    initialDelay: Long = 100,
    maxDelay: Long = 1000,
    backoff: Double = 2.0,
    block: suspend () -> T
): T {
    var currentDelay = initialDelay
    var lastException: Exception? = null

    repeat(times) {
        try {
            return block()
        } catch (e: Exception) {
            lastException = e
            if (it < times - 1) {
                kotlinx.coroutines.delay(currentDelay)
                currentDelay = (currentDelay * backoff).toLong().coerceAtMost(maxDelay)
            }
        }
    }

    throw lastException ?: Exception("Unknown error after $times retries")
}

// ==================== Logging ====================

object LoggingUtils {
    
    fun logApiCall(method: String, url: String, statusCode: Int, duration: Long) {
        Timber.d("API [$method] $url [$statusCode] (${duration}ms)")
    }

    fun logError(tag: String, message: String, exception: Exception? = null) {
        if (exception != null) {
            Timber.e(exception, "$tag: $message")
        } else {
            Timber.e("$tag: $message")
        }
    }

    fun logWarning(tag: String, message: String) {
        Timber.w("$tag: $message")
    }

    fun logInfo(tag: String, message: String) {
        Timber.i("$tag: $message")
    }

    fun logDebug(tag: String, message: String) {
        Timber.d("$tag: $message")
    }
}
