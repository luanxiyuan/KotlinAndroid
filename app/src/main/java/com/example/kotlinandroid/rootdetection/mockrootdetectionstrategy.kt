package com.example.kotlinandroid.rootdetection

import android.content.Context

/**
 * 模拟Root检测策略，用于测试
 */
class MockRootDetectionStrategy(
    private val mockIsRooted: Boolean = false
) : IRootDetectionStrategy {

    override suspend fun isRooted(context: Context): Boolean {
        // 模拟网络延迟
        kotlinx.coroutines.delay(500)
        // 返回预设的模拟值
        return mockIsRooted
    }

    override fun getStrategyName(): String = "MockRootDetection"
}
