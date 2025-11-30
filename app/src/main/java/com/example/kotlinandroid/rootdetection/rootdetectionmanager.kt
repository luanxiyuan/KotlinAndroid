package com.example.kotlinandroid.rootdetection

import android.app.Activity
import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Root检测管理类
 */
class RootDetectionManager(
    private val context: Context,
    private val config: RootDetectionConfig = RootDetectionConfig()
) : DefaultLifecycleObserver {

    // 使用策略模式
    private val detectionStrategy = RootDetectionStrategyFactory.createStrategy(config.detectionStrategyType)
    private val storage = RootDetectionStorage(context)
    private var coroutineScope: CoroutineScope? = null

    // UI状态
    var showDialog by mutableStateOf(false)
        private set

    // 初始化
    fun initialize(coroutineScope: CoroutineScope) {
        this.coroutineScope = coroutineScope

        // 应用启动时检测
        if (config.checkOnAppStart) {
            checkRootIfNeeded()
        }
    }

    // 网络请求前检测
    fun checkBeforeNetworkRequest() {
        if (config.checkBeforeNetworkRequest) {
            checkRootIfNeeded()
        }
    }

    // 应用从后台恢复时检测
    override fun onResume(owner: LifecycleOwner) {
        super.onResume(owner)
        if (config.checkOnAppResume) {
            checkRootIfNeeded()
        }
    }

    // 检查是否需要Root检测
    private fun checkRootIfNeeded() {
        // 检查缓存是否过期
        val currentTime = System.currentTimeMillis()
        val lastCheckTime = storage.getLastCheckTime()
        val isCacheExpired = currentTime - lastCheckTime > config.cacheTimeMillis

        // 检查用户之前的选择
        val userChoice = storage.getUserChoice()

        // 如果用户之前选择了继续使用且缓存未过期，则不需要再次检测
        if (userChoice == true && !isCacheExpired) {
            return
        }

        // 执行检测
        coroutineScope?.launch(Dispatchers.IO) {
            val isRooted = detectionStrategy.isRooted(context)

            // 保存检测结果
            storage.saveResult(isRooted)

            // 如果设备已Root且用户之前没有选择继续使用，则显示对话框
            if (isRooted && userChoice != true) {
                showDialog = true
            }
        }
    }

    // 用户选择继续使用
    fun onContinueUsingApp() {
        storage.saveResult(storage.isRooted(), true)
        showDialog = false
    }

    // 用户选择退出应用
    fun onExitApp(activity: Activity) {
        storage.saveResult(storage.isRooted(), false)
        showDialog = false
        activity.finishAffinity()
    }

    // 关闭对话框（不保存选择）
    fun onDismissDialog() {
        showDialog = false
    }
    
    // 获取当前使用的检测策略名称（用于调试）
    fun getCurrentStrategyName(): String = detectionStrategy.getStrategyName()
}
