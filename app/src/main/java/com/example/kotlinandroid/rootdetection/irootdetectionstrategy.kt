package com.example.kotlinandroid.rootdetection

import android.content.Context

/**
 * Root检测策略接口
 */
interface IRootDetectionStrategy {
    /**
     * 检测设备是否已Root
     * @param context 应用上下文
     * @return 是否已Root
     */
    suspend fun isRooted(context: Context): Boolean

    /**
     * 获取策略名称
     */
    fun getStrategyName(): String
}
