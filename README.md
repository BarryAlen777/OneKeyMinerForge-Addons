# OneKeyMiner Addons · Minecraft 1.16.5

客户端附属。安装对应版本的 OneKeyMiner 和所选加载器，Fabric 端另需 Fabric API 0.42.0。Forge 使用 36.2.40。

本分支绘制合并连锁轮廓。Fabric 读取 OneKeyMinerAPI 的预览，Forge 与主模组计数一致，显示挖掘、交互、种植中数量最多的一组同步坐标。计数和 HUD 设置由主模组提供。需要带相应接口的 OKM。没有移植新版的撤回、滚轮切换和独立设置界面。

## 构建与测试

安装 JDK 21 和 JDK 8，以 JDK 21 运行根目录的 `./gradlew build`。两端成品位于 `build/libs/`。

构建执行共享算法回归，并分别在两个平台的 Minecraft 类路径上运行 `verifyOutline`，检查相邻方块合并、远坐标和缓存重置。它们是 JVM 测试，不启动 GameTest 服务器。客户端验收需在游戏内检查连锁、移动视角、隐藏 HUD 和退出世界。
