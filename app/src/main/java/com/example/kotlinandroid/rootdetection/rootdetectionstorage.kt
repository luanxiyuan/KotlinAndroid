package com.example.kotlinandroid.rootdetection

import android.content.Context
import android.content.SharedPreferences

/**
 * Root检测结果存储类
 */
class RootDetectionStorage(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    companion object {
        private const val PREFS_NAME = "root_detection_prefs"
        private const val KEY_IS_ROOTED = "is_rooted"
        private const val KEY_USER_CHOICE = "user_choice" // true: 继续使用, false: 退出应用
        private const val KEY_LAST_CHECK_TIME = "last_check_time"
    }

    /**
     * 保存检测结果
     */
    fun saveResult(isRooted: Boolean, userChoice: Boolean? = null) {
        prefs.edit().apply {
            putBoolean(KEY_IS_ROOTED, isRooted)
            putLong(KEY_LAST_CHECK_TIME, System.currentTimeMillis())
            userChoice?.let { putBoolean(KEY_USER_CHOICE, it) }
            apply()
        }
    }

    /**
     * 获取是否已Root
     */
    fun isRooted(): Boolean = prefs.getBoolean(KEY_IS_ROOTED, false)

    /**
     * 获取用户选择
     */
    fun getUserChoice(): Boolean? = 
        if (prefs.contains(KEY_USER_CHOICE)) prefs.getBoolean(KEY_USER_CHOICE, false) else null

    /**
     * 获取上次检测时间
     */
    fun getLastCheckTime(): Long = prefs.getLong(KEY_LAST_CHECK_TIME, 0)

    /**
     * 清除所有存储的数据
     */
    fun clear() {
        prefs.edit().clear().apply()
    }
}
