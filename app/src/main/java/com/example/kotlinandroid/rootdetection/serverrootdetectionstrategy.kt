package com.example.kotlinandroid.rootdetection

import android.content.Context
import kotlinx.coroutines.delay

/**
 * 服务端Root检测策略实现（占位符）
 * 实际实现可能涉及网络请求到服务端验证设备信息
 */
class ServerRootDetectionStrategy : IRootDetectionStrategy {

    override suspend fun isRooted(context: Context): Boolean {
        // 这里只是占位符实现
        // 实际实现可能需要：
        // 1. 收集设备信息
        // 2. 发送到服务端
        // 3. 服务端验证设备是否Root
        // 4. 返回验证结果

        // 模拟网络延迟
        delay(1000)

        // 默认返回false（未Root），实际实现应根据服务端返回结果
        return false
    }

    override fun getStrategyName(): String = "ServerRootDetection"
}
