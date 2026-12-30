# OneKeyMiner Addons（一键连锁附加）

提供连锁轮廓、准星旁计数、可选粒子和音效。按 N 打开设置，按住 V 预览交互目标。

Fabric 读取 OneKeyMinerAPI，Forge 读取 ChainPositionStore。无法获取预览时使用本地扫描。旧版 OKM 没有新版的连锁事件与形状切换接口，不能依赖服务端撤回、滚轮切换或策略同步。

## Minecraft 1.18.1

本分支构建 fabric、forge。使用 JDK 21 运行 Gradle，游戏编译和测试使用 JDK 17。
Windows PowerShell 使用 `.\gradlew.bat`，其他系统使用 `./gradlew`。

```sh
./gradlew build
./gradlew runGameTestServer
./gradlew -Ploaders=common :common:runRegressionTests
```

构建产物位于 `build/libs`。构建会执行纯 Java 回归和游戏内测试。
GameTest 报告位于 `<加载器>/build/gameTest/1.18.1/report.xml`，覆盖扫描、轮廓、斜向连接、数量及距离限制和交互过滤。
客户端渲染、按键、OKM 联动与撤回需另行在游戏内验证。

Fabric 需要 Fabric API，配置位于 `config/onekeyminer_addons.properties`。

## 功能

### 连锁可视化

- 按住 OneKeyMiner 的连锁键时，显示整组可连锁方块轮廓，支持统一外轮廓 / 逐方块线框两种画法。
- 准星小框每帧跟随准星，不再随整组预览时隐时现；整组轮廓在主模组发布新结果后立即显示，切换到别处时不显示旧位置的整组。
- 准星旁显示可连锁数量；本地预判时标注“（估算）”。
- 超过 1500 方块自动切换统一外轮廓保帧数，聊天栏提示一次。
- 可选粒子连线与递进提示音，默认关闭，纯本地。
- 剪羊毛时，只有按住连锁键、手持剪刀并瞄准可剪的羊，才显示羊群高亮。
- 提供自定义渲染管线开关，关闭后改用原版线渲染层，减少渲染冲突。

## 致谢

- 原模组 **OneKeyMiner Chainable Visuals** 及原作者。
