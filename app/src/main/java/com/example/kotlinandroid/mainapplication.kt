package com.example.kotlinandroid

import android.app.Application
import com.example.kotlinandroid.rootdetection.MockRootDetectionStrategy
import com.example.kotlinandroid.rootdetection.RootDetectionConfig
import com.example.kotlinandroid.rootdetection.RootDetectionManager
import com.example.kotlinandroid.rootdetection.RootDetectionStrategyFactory
import kotlinx.coroutines.launch

/**
 * 应用程序类，用于全局初始化
 */
class MainApplication : Application() {
    // 全局Root检测管理器
    lateinit var rootDetectionManager: RootDetectionManager
        private set

    // 测试模式标志，设置为true将模拟设备已Root
    private val isTestMode = true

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

        // 如果是测试模式，替换为模拟策略
        if (isTestMode) {
            // 创建一个使用模拟策略的配置
            val testConfig = RootDetectionConfig(
                dialogTitle = "安全提示",
                dialogMessage = "检测到您的设备已获得Root权限，这可能会对您的数据安全造成风险。是否继续使用应用？",
                continueButtonText = "继续使用",
                exitButtonText = "退出应用",
                detectionStrategyType = RootDetectionStrategyFactory.DetectionStrategyType.CLIENT_ONLY
            )

            // 创建一个测试用的RootDetectionManager
            rootDetectionManager = object : RootDetectionManager(this, testConfig) {
                private val mockStrategy = MockRootDetectionStrategy(mockIsRooted = true)

                // 重写检测方法，使用模拟策略
                fun checkRootIfNeeded() {
                    val storage = com.example.kotlinandroid.rootdetection.RootDetectionStorage(this@MainApplication)
                    val coroutineScope = kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.Main)

                    // 检查缓存是否过期
                    val currentTime = System.currentTimeMillis()
                    val lastCheckTime = storage.getLastCheckTime()
                    val isCacheExpired = currentTime - lastCheckTime > testConfig.cacheTimeMillis

                    // 检查用户之前的选择
                    val userChoice = storage.getUserChoice()

                    // 如果用户之前选择了继续使用且缓存未过期，则不需要再次检测
                    if (userChoice != true && isCacheExpired) {
                        // 执行检测
                        coroutineScope.launch(kotlinx.coroutines.Dispatchers.IO) {
                            val isRooted = mockStrategy.isRooted(this@MainApplication)

                            // 保存检测结果
                            storage.saveResult(isRooted)

                            // 如果设备已Root且用户之前没有选择继续使用，则显示对话框
                            if (isRooted && userChoice != true) {
                                kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                                    showDialog = true
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
