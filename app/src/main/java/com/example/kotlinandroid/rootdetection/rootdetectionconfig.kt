package com.example.kotlinandroid.rootdetection

import android.content.Context

/**
 * Root检测配置类
 */
data class RootDetectionConfig(
    // 缓存时间（毫秒），默认为1小时
    val cacheTimeMillis: Long = 3600000,
    // 是否在应用启动时检测
    val checkOnAppStart: Boolean = true,
    // 是否在网络请求前检测
    val checkBeforeNetworkRequest: Boolean = true,
    // 是否在应用从后台恢复时检测
    val checkOnAppResume: Boolean = true,
    // 根检测提示框标题
    val dialogTitle: String = "安全提示",
    // 根检测提示框内容
    val dialogMessage: String = "检测到您的设备已获得Root权限，这可能会对您的数据安全造成风险。是否继续使用应用？",
    // 继续使用按钮文本
    val continueButtonText: String = "继续使用",
    // 退出应用按钮文本
    val exitButtonText: String = "退出应用",
    // 检测策略类型，默认为仅客户端检测
    val detectionStrategyType: RootDetectionStrategyFactory.DetectionStrategyType = RootDetectionStrategyFactory.DetectionStrategyType.CLIENT_ONLY
)
