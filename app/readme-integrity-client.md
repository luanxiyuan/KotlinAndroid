### 需求
在android应用里面检测，判断当前设备是否是一个rooted device，如果是的话，弹出提示框，用户可以选择是否继续使用该应用，继续使用则继续，不继续则退出应用。

具体要求：
 - 只使用客户端检测方式
 - 多种方法组合检测，因为单一方法可能被绕过
 - 检测操作应该在kotlin协程执行
 - 考虑到性能和电池消耗，不要频繁进行检测，需要检测的时刻包括：
  - 应用启动时
  - 网络请求前
  - 应用从后台恢复时
 - 可以将检测结果缓存一段时间1小时（可配置），如果缓存时间到了，则重新检测
 - 需要考虑检测过程中，如果用户点击了继续使用，则将结果持久化，下次启动应用时，不需要再检测
 - 需要考虑检测过程中，如果用户点击了不继续使用，则将结果持久化，下次启动应用时，再次检测并弹出提示框供用户选择
 - 使用kotlin，将检测相关的代码封装成一个库，方便其他应用使用


### 实现思路
#### 主要组件：
 - RootDetectionConfig.kt - 配置类，允许自定义Root检测的各种参数，如缓存时间、检测时机、对话框文本等。
 - RootDetectionStorage.kt - 存储类，用于持久化Root检测结果和用户选择，使用SharedPreferences实现。
 - RootDetector.kt - 核心检测类，实现了多种Root检测方法：
    - 检查su二进制文件
    - 检查常见的Root相关文件
    - 检查系统属性
    - 检查常见的Root管理应用
    - 检查测试密钥
 - RootDetectionDialog.kt - UI组件，用于显示Root检测提示对话框。
 - RootDetectionManager.kt - 管理类，整合所有功能，处理检测逻辑和用户交互，实现了生命周期感知。
 - MainApplication.kt - 应用程序类，用于全局初始化Root检测管理器。
 - MainActivity.kt - 主活动，集成Root检测功能，在应用启动时初始化检测。
#### 主要特性：
 - 使用Kotlin协程执行检测操作，避免阻塞主线程
 - 实现了结果缓存机制（默认1小时，可配置）
 - 在应用启动、网络请求前、应用从后台恢复时自动检测
 - 用户选择会被持久化存储，下次启动时根据选择决定是否再次检测
 - 多种检测方法组合，提高检测准确性
 - 封装成库，方便其他应用使用
 - 这个实现满足了readme-integrity-client.md中的所有要求，并提供了一个完整的Root检测解决方案。

#### 主要改进：

 - 创建策略接口 - IRootDetectionStrategy 定义了所有检测策略必须实现的方法

 - 实现客户端检测策略 - ClientRootDetectionStrategy 包含了所有客户端检测方法

 - 创建服务端检测策略 - ServerRootDetectionStrategy 作为占位符，将来可以实现服务端检测

 - 实现混合检测策略 - HybridRootDetectionStrategy 结合客户端和服务端检测

 - 创建策略工厂 - RootDetectionStrategyFactory 负责根据配置创建相应的检测策略

 - 更新配置类 - 在 RootDetectionConfig 中添加了策略类型配置项

 - 更新管理器类 - RootDetectionManager 现在使用策略模式，通过工厂获取检测策略

 - 更新应用类 - 在 MainApplication 中配置了默认使用的检测策略

现在，您可以通过简单地修改 RootDetectionConfig 中的 detectionStrategyType 参数来切换不同的检测方案：
```
// 使用客户端检测
detectionStrategyType = RootDetectionStrategyFactory.DetectionStrategyType.CLIENT_ONLY

// 使用服务端检测
detectionStrategyType = RootDetectionStrategyFactory.DetectionStrategyType.SERVER_ONLY

// 使用混合检测
detectionStrategyType = RootDetectionStrategyFactory.DetectionStrategyType.HYBRID
```
这种设计使您的代码更加灵活和可扩展，未来添加新的检测策略也变得非常简单，只需实现 IRootDetectionStrategy 接口并在工厂类中添加相应的创建逻辑即可。
