package com.example.kotlinandroid

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBox
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewScreenSizes
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.kotlinandroid.rootdetection.RootDetectionConfig
import com.example.kotlinandroid.rootdetection.RootDetectionDialog
import com.example.kotlinandroid.rootdetection.RootDetectionDebugger
import com.example.kotlinandroid.rootdetection.RootDetectionManager
import com.example.kotlinandroid.ui.theme.KotlinAndroidTheme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private lateinit var rootDetectionManager: RootDetectionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // 初始化Root检测管理器
        rootDetectionManager = RootDetectionManager(
            context = this,
            config = RootDetectionConfig(
                dialogTitle = "安全提示",
                dialogMessage = "检测到您的设备已获得Root权限，这可能会对您的数据安全造成风险。是否继续使用应用？",
                continueButtonText = "继续使用",
                exitButtonText = "退出应用"
            )
        )

        setContent {
            KotlinAndroidTheme {
                val lifecycleOwner = LocalLifecycleOwner.current
                val coroutineScope = remember { CoroutineScope(Dispatchers.Main) }

                // 初始化Root检测
                LaunchedEffect(Unit) {
                    rootDetectionManager.initialize(coroutineScope)
                    lifecycleOwner.lifecycle.addObserver(rootDetectionManager)

                    // 打印调试信息
                    RootDetectionDebugger.printCurrentStrategy(rootDetectionManager)
                    RootDetectionDebugger.printUserChoice(context)
                }

                KotlinAndroidApp(
                    rootDetectionManager = rootDetectionManager,
                    onExitApp = { finishAffinity() }
                )
            }
        }
    }
}

@PreviewScreenSizes
@Composable
fun KotlinAndroidApp(
    rootDetectionManager: RootDetectionManager = RootDetectionManager(
        context = androidx.compose.ui.platform.LocalContext.current,
        config = RootDetectionConfig()
    ),
    onExitApp: () -> Unit = {}
) {
    var currentDestination by rememberSaveable { mutableStateOf(AppDestinations.HOME) }

    NavigationSuiteScaffold(
        navigationSuiteItems = {
            AppDestinations.entries.forEach {
                item(
                    icon = {
                        Icon(
                            it.icon,
                            contentDescription = it.label
                        )
                    },
                    label = { Text(it.label) },
                    selected = it == currentDestination,
                    onClick = { currentDestination = it }
                )
            }
        }
    ) {
        Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
            Greeting(
                name = "Android",
                modifier = Modifier.padding(innerPadding)
            )

            // Root检测对话框
            RootDetectionDialog(
                showDialog = rootDetectionManager.showDialog,
                onDismiss = { rootDetectionManager.onDismissDialog() },
                onContinue = { rootDetectionManager.onContinueUsingApp() },
                onExit = { onExitApp() },
                config = RootDetectionConfig()
            )
        }
    }
}

enum class AppDestinations(
    val label: String,
    val icon: ImageVector,
) {
    HOME("Home", Icons.Default.Home),
    FAVORITES("Favorites", Icons.Default.Favorite),
    PROFILE("Profile", Icons.Default.AccountBox),
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    KotlinAndroidTheme {
        Greeting("Android")
    }
}