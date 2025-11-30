package com.example.kotlinandroid.rootdetection

import android.content.Context
import android.os.Build
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

/**
 * 客户端Root检测策略实现
 */
class ClientRootDetectionStrategy : IRootDetectionStrategy {

    override suspend fun isRooted(context: Context): Boolean = withContext(Dispatchers.IO) {
        // 多种方法组合检测
        checkSuBinary() || 
        checkRootFiles() || 
        checkSystemProps() || 
        checkDangerousApps(context) ||
        checkTestKeys()
    }

    override fun getStrategyName(): String = "ClientRootDetection"

    /**
     * 检查是否存在su二进制文件
     */
    private fun checkSuBinary(): Boolean {
        val paths = arrayOf(
            "/system/bin/su",
            "/system/xbin/su",
            "/sbin/su",
            "/system/sd/xbin/su",
            "/system/bin/failsafe/su",
            "/data/local/xbin/su",
            "/data/local/bin/su",
            "/system/sd/xbin/su",
            "/system/bin/failsafe/su",
            "/data/local/su"
        )

        return paths.any { path ->
            try {
                File(path).exists()
            } catch (e: Exception) {
                false
            }
        }
    }

    /**
     * 检查常见的Root相关文件
     */
    private fun checkRootFiles(): Boolean {
        val paths = arrayOf(
            "/system/app/Superuser.apk",
            "/sbin/su",
            "/system/bin/su",
            "/system/xbin/su",
            "/data/local/xbin/su",
            "/data/local/bin/su",
            "/system/sd/xbin/su",
            "/system/bin/failsafe/su",
            "/data/local/su",
            "/system/xbin/busybox",
            "/system/bin/busybox",
            "/data/local/busybox",
            "/system/xbin/daemonsu",
            "/system/etc/init.d/99SuperSUDaemon",
            "/system/bin/.ext/su",
            "/system/usr/we-need-root/su-backup",
            "/system/xbin/bu",
            "/system/bin/.ext/",
            "/system/etc/init.d/",
            "/data/local/tmp/",
            "/dev/com.koushikdutta.superuser.daemon/"
        )

        return paths.any { path ->
            try {
                val file = File(path)
                file.exists() && file.canRead()
            } catch (e: Exception) {
                false
            }
        }
    }

    /**
     * 检查系统属性
     */
    private fun checkSystemProps(): Boolean {
        val props = arrayOf(
            "ro.secure",
            "ro.debuggable",
            "service.adb.root",
            "ro.build.selinux"
        )

        return props.any { prop ->
            try {
                val value = getSystemProperty(prop)
                when (prop) {
                    "ro.secure" -> value == "0"
                    "ro.debuggable" -> value == "1"
                    "service.adb.root" -> value == "1"
                    "ro.build.selinux" -> value == "1"
                    else -> false
                }
            } catch (e: Exception) {
                false
            }
        }
    }

    /**
     * 获取系统属性
     */
    private fun getSystemProperty(key: String): String {
        return try {
            val cl = Class.forName("android.os.SystemProperties")
            val get = cl.getMethod("get", String::class.java)
            get.invoke(null, key) as String
        } catch (e: Exception) {
            ""
        }
    }

    /**
     * 检查常见的Root管理应用
     */
    private fun checkDangerousApps(context: Context): Boolean {
        val rootApps = arrayOf(
            "com.noshufou.android.su",
            "com.noshufou.android.su.elite",
            "eu.chainfire.supersu",
            "com.koushikdutta.superuser",
            "com.thirdparty.superuser",
            "com.yellowes.su",
            "com.topjohnwu.magisk",
            "com.kingroot.kinguser",
            "com.kingo.root",
            "com.smedialink.oneclickroot",
            "com.zhiqupk.root.global",
            "com.alephzain.framaroot",
            "com.ramdroid.appquarantine",
            "com.ramdroid.appquarantinepro",
            "com.devadvance.rootcloak",
            "com.devadvance.rootcloakplus",
            "de.robv.android.xposed.installer",
            "com.saurik.substrate",
            "com.zachspong.temprootremovejb",
            "com.amphoras.hidemyroot",
            "com.amphoras.hidemyrootadfree",
            "com.formyhm.hiderootPremium",
            "com.formyhm.hideroot"
        )

        return rootApps.any { packageName ->
            try {
                context.packageManager.getPackageInfo(packageName, 0)
                true
            } catch (e: Exception) {
                false
            }
        }
    }

    /**
     * 检查测试密钥
     */
    private fun checkTestKeys(): Boolean {
        return try {
            val buildTags = Build.TAGS
            buildTags != null && buildTags.contains("test-keys")
        } catch (e: Exception) {
            false
        }
    }
}
