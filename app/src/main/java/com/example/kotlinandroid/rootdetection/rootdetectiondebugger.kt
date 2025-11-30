package com.example.kotlinandroid.rootdetection

import android.content.Context
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Root检测调试工具类
 */
object RootDetectionDebugger {
    private const val TAG = "RootDetectionDebug"

    /**
     * 打印当前使用的检测策略
     */
    fun printCurrentStrategy(manager: RootDetectionManager) {
        Log.d(TAG, "当前使用的检测策略: ${manager.getCurrentStrategyName()}")
    }

    /**
     * 手动执行检测并打印结果
     */
    fun performDetectionAndPrint(context: Context, strategy: IRootDetectionStrategy) {
        CoroutineScope(Dispatchers.IO).launch {
            val isRooted = strategy.isRooted(context)
            Log.d(TAG, "检测结果: ${if (isRooted) "设备已Root" else "设备未Root"}")
        }
    }

    /**
     * 打印存储的用户选择
     */
    fun printUserChoice(context: Context) {
        val storage = RootDetectionStorage(context)
        val userChoice = storage.getUserChoice()
        val lastCheckTime = storage.getLastCheckTime()

        Log.d(TAG, "用户选择: ${when (userChoice) {
            null -> "尚未选择"
            true -> "继续使用"
            false -> "退出应用"
        }}")

        Log.d(TAG, "上次检测时间: ${if (lastCheckTime > 0) {
            java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss", java.util.Locale.getDefault())
                .format(java.util.Date(lastCheckTime))
        } else {
            "尚未检测"
        }}")
    }
}
