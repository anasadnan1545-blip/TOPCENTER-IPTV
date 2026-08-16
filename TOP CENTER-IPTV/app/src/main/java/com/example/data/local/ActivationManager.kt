package com.example.data.local

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ActivationManager(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("TopCenterPrefs", Context.MODE_PRIVATE)

    private val _isActivated = MutableStateFlow(prefs.getBoolean(KEY_IS_ACTIVATED, true))
    val isActivated: StateFlow<Boolean> = _isActivated.asStateFlow()

    private val _planType = MutableStateFlow(
        prefs.getString(KEY_PLAN_TYPE, "باقة VIP المفتوحة 10 سنوات (TOP10Y)") ?: "باقة VIP المفتوحة 10 سنوات (TOP10Y)"
    )
    val planType: StateFlow<String> = _planType.asStateFlow()

    private val _activationCode = MutableStateFlow(
        prefs.getString(KEY_CODE, "TOP10Y-KEY-90001") ?: "TOP10Y-KEY-90001"
    )
    val activationCode: StateFlow<String> = _activationCode.asStateFlow()

    private val _hasSelectedDeviceMode = MutableStateFlow(prefs.getBoolean(KEY_HAS_SELECTED_DEVICE, false))
    val hasSelectedDeviceMode: StateFlow<Boolean> = _hasSelectedDeviceMode.asStateFlow()

    private val _deviceMode = MutableStateFlow(prefs.getString(KEY_DEVICE_MODE, "TV_SCREEN") ?: "TV_SCREEN")
    val deviceMode: StateFlow<String> = _deviceMode.asStateFlow()

    fun saveDeviceMode(isTvMode: Boolean) {
        val modeStr = if (isTvMode) "TV_SCREEN" else "PHONE_MOBILE"
        prefs.edit()
            .putBoolean(KEY_HAS_SELECTED_DEVICE, true)
            .putString(KEY_DEVICE_MODE, modeStr)
            .apply()

        _hasSelectedDeviceMode.value = true
        _deviceMode.value = modeStr
    }

    fun resetDeviceSelection() {
        prefs.edit()
            .putBoolean(KEY_HAS_SELECTED_DEVICE, false)
            .apply()
        _hasSelectedDeviceMode.value = false
    }

    fun saveActivation(
        code: String,
        plan: String = "باقة سنة واحدة الاقتصادية عبر السحابة",
        customExpiryDays: Int = 365
    ) {
        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val activationDate = dateFormat.format(Date())
        val expiryTime = System.currentTimeMillis() + (customExpiryDays.toLong() * 24 * 60 * 60 * 1000)
        val expiryDate = dateFormat.format(Date(expiryTime))

        prefs.edit()
            .putBoolean(KEY_IS_ACTIVATED, true)
            .putString(KEY_PLAN_TYPE, plan)
            .putString(KEY_CODE, code)
            .putString(KEY_ACTIVATION_DATE, activationDate)
            .putString(KEY_EXPIRY_DATE, expiryDate)
            .putString(KEY_MAC_ADDRESS, "TC-8821-4K-990A")
            .putString(KEY_SERVER_NODE, "Cloud Edge EU/MENA - Ultra 4K")
            .apply()

        _isActivated.value = true
        _planType.value = plan
        _activationCode.value = code
    }

    fun deactivate() {
        prefs.edit()
            .putBoolean(KEY_IS_ACTIVATED, false)
            .putString(KEY_CODE, "")
            .apply()

        _isActivated.value = false
        _activationCode.value = ""
    }

    fun getExpiryDate(): String {
        return prefs.getString(KEY_EXPIRY_DATE, "2036-08-15") ?: "2036-08-15"
    }

    fun getActivationDate(): String {
        return prefs.getString(KEY_ACTIVATION_DATE, "2026-08-15") ?: "2026-08-15"
    }

    fun getServerNode(): String {
        return prefs.getString(KEY_SERVER_NODE, "Cloud Edge EU/MENA - Ultra 4K") ?: "Cloud Edge EU/MENA - Ultra 4K"
    }

    fun getMacAddress(): String {
        return prefs.getString(KEY_MAC_ADDRESS, "TC-8821-4K-990A") ?: "TC-8821-4K-990A"
    }

    companion object {
        private const val KEY_IS_ACTIVATED = "isActivated"
        private const val KEY_PLAN_TYPE = "planType"
        private const val KEY_CODE = "activationCode"
        private const val KEY_ACTIVATION_DATE = "activationDate"
        private const val KEY_EXPIRY_DATE = "expiryDate"
        private const val KEY_MAC_ADDRESS = "macAddress"
        private const val KEY_SERVER_NODE = "serverNode"
        private const val KEY_HAS_SELECTED_DEVICE = "hasSelectedDevice"
        private const val KEY_DEVICE_MODE = "deviceMode"
    }
}
