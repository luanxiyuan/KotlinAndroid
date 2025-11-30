package com.example.kotlinandroid

import android.app.Application
import com.example.kotlinandroid.rootdetection.RootDetectionConfig
import com.example.kotlinandroid.rootdetection.RootDetectionManager
import com.example.kotlinandroid.rootdetection.RootDetectionStrategyFactory

/**
 * 应用程序类，用于全局初始化
 */
class MainApplication : Application() {
    // 全局Root检测管理器
    lateinit var rootDetectionManager: RootDetectionManager
        private set

    override fun onCreate() {
        super.onCreate()

        // 初始化Root检测管理器
        rootDetectionManager = RootDetectionManager(
            context = this,
            config = RootDetectionConfig(
                dialogTitle = "安全提示",
                dialogMessage = "检测到您的设备已获得Root权限，这可能会对您的数据安全造成风险。是否继续使用应用？",
                continueButtonText = "继续使用",
                exitButtonText = "退出应用",
                // 可以在这里切换不同的检测策略
                detectionStrategyType = RootDetectionStrategyFactory.DetectionStrategyType.CLIENT_ONLY
            )
        )
    }
}
