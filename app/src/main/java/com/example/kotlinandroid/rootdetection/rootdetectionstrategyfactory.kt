package com.example.kotlinandroid.rootdetection

import android.content.Context

/**
 * Root检测策略工厂类
 */
object RootDetectionStrategyFactory {

    /**
     * 检测策略类型枚举
     */
    enum class DetectionStrategyType {
        CLIENT_ONLY,    // 仅使用客户端检测
        SERVER_ONLY,    // 仅使用服务端检测
        HYBRID          // 混合检测（客户端+服务端）
    }

    /**
     * 根据类型创建检测策略
     */
    fun createStrategy(type: DetectionStrategyType): IRootDetectionStrategy {
        return when (type) {
            DetectionStrategyType.CLIENT_ONLY -> ClientRootDetectionStrategy()
            DetectionStrategyType.SERVER_ONLY -> ServerRootDetectionStrategy()
            DetectionStrategyType.HYBRID -> HybridRootDetectionStrategy()
        }
    }
}

/**
 * 混合检测策略实现（客户端+服务端）
 */
class HybridRootDetectionStrategy : IRootDetectionStrategy {

    private val clientStrategy = ClientRootDetectionStrategy()
    private val serverStrategy = ServerRootDetectionStrategy()

    override suspend fun isRooted(context: Context): Boolean {
        // 先进行客户端检测，如果已Root则直接返回
        if (clientStrategy.isRooted(context)) {
            return true
        }

        // 如果客户端检测未Root，再进行服务端检测
        return serverStrategy.isRooted(context)
    }

    override fun getStrategyName(): String = "HybridRootDetection"
}
