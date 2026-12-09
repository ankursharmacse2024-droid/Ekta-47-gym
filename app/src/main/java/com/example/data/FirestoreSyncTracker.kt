package com.example.data

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

/**
 * Immutable snapshot of Firestore cloud connectivity and synchronization status.
 */
data class SyncConnectionInfo(
    val lastSyncMillis: Long = System.currentTimeMillis(),
    val shortTime: String = "Just now",
    val fullDetailText: String = "Live cloud sync verified",
    val isFromCache: Boolean = false,
    val hasPendingWrites: Boolean = false,
    val lastOperation: String? = null
)

/**
 * Simple helper service using StateFlow to observe Firestore connection state and
 * repository operation results, providing staff with live confidence in
 * cloud connectivity and synchronization.
 */
object FirestoreSyncTracker {
    private val istFormat = SimpleDateFormat("hh:mm:ss a", Locale.ENGLISH).apply {
        timeZone = TimeZone.getTimeZone("Asia/Kolkata")
    }

    private val shortIstFormat = SimpleDateFormat("hh:mm a", Locale.ENGLISH).apply {
        timeZone = TimeZone.getTimeZone("Asia/Kolkata")
    }

    private val _lastSyncMillis = MutableStateFlow(System.currentTimeMillis())
    val lastSyncMillis: StateFlow<Long> = _lastSyncMillis.asStateFlow()

    private val _isFromCache = MutableStateFlow(false)
    val isFromCache: StateFlow<Boolean> = _isFromCache.asStateFlow()

    private val _hasPendingWrites = MutableStateFlow(false)
    val hasPendingWrites: StateFlow<Boolean> = _hasPendingWrites.asStateFlow()

    private val _connectionInfo = MutableStateFlow(
        SyncConnectionInfo(
            lastSyncMillis = System.currentTimeMillis(),
            shortTime = shortIstFormat.format(Date()) + " IST",
            fullDetailText = "Connected to Firestore cloud database"
        )
    )
    val connectionInfo: StateFlow<SyncConnectionInfo> = _connectionInfo.asStateFlow()

    fun recordSync(
        isFromCache: Boolean = false,
        hasPendingWrites: Boolean = false,
        sourceDescription: String? = null
    ) {
        val now = System.currentTimeMillis()
        _lastSyncMillis.value = now
        _isFromCache.value = isFromCache
        _hasPendingWrites.value = hasPendingWrites

        val timeStr = istFormat.format(Date(now))
        val shortTimeStr = shortIstFormat.format(Date(now)) + " IST"
        val status = when {
            hasPendingWrites -> "Uploading local changes to cloud… (Last: $timeStr IST)"
            isFromCache -> "Offline cache active • Last synced: $timeStr IST"
            sourceDescription != null -> "Live cloud sync ($sourceDescription) • $timeStr IST"
            else -> "Live cloud sync verified • $timeStr IST"
        }
        _connectionInfo.value = SyncConnectionInfo(
            lastSyncMillis = now,
            shortTime = shortTimeStr,
            fullDetailText = status,
            isFromCache = isFromCache,
            hasPendingWrites = hasPendingWrites,
            lastOperation = sourceDescription
        )
    }

    fun recordOperationSuccess(operationName: String) {
        val now = System.currentTimeMillis()
        _lastSyncMillis.value = now
        _isFromCache.value = false
        _hasPendingWrites.value = false

        val timeStr = istFormat.format(Date(now))
        val shortTimeStr = shortIstFormat.format(Date(now)) + " IST"
        _connectionInfo.value = SyncConnectionInfo(
            lastSyncMillis = now,
            shortTime = shortTimeStr,
            fullDetailText = "$operationName persisted to cloud • $timeStr IST",
            isFromCache = false,
            hasPendingWrites = false,
            lastOperation = operationName
        )
    }

    fun recordOperationFailure(operationName: String, error: String) {
        val now = System.currentTimeMillis()
        _lastSyncMillis.value = now
        _isFromCache.value = true
        _hasPendingWrites.value = true

        val timeStr = istFormat.format(Date(now))
        val shortTimeStr = shortIstFormat.format(Date(now)) + " IST"
        _connectionInfo.value = SyncConnectionInfo(
            lastSyncMillis = now,
            shortTime = shortTimeStr,
            fullDetailText = "Failed: $operationName ($error) • $timeStr IST",
            isFromCache = true,
            hasPendingWrites = true,
            lastOperation = operationName
        )
    }

    fun getShortFormattedTime(): String {
        return _connectionInfo.value.shortTime
    }

    fun getFreshnessStatusText(): String {
        return _connectionInfo.value.fullDetailText
    }
}
