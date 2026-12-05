# MSCW HUD

从浏览器共享 MapleStory Classic World 的游戏窗口，通过 OCR 读取角色、地图、HP、MP 和 EXP。

## 运行 Web 应用

```sh
./kotlin run -m webApp
```

打开命令输出的本地地址，点 HUD 上的播放按钮并选择游戏窗口。屏幕共享需要支持该功能的浏览器，并在 localhost 或 HTTPS 上运行。首次识别会联网加载 OCR 模型。

## Compose Preview

用安装了 Kotlin Toolchain 和 Android 插件的 IntelliJ IDEA 导入项目，打开 `shared/src/ui/HudPreviews.kt` 的 Preview 面板。里面有窄屏待机和宽屏识别中两种示例。预览使用固定的 UI 状态，可以直接显示 HUD 卡片。

`shared` 声明了 `android` target 来提供 Preview 所需的 Android 渲染环境。实际的屏幕共享与 OCR 运行在 Web/Wasm 上。

## 代码结构

- `shared/src/ui` 包含 Compose 界面、主题和 `HudViewModel`。界面按生命周期收集 `StateFlow<HudUiState>`，并将用户操作回传给 ViewModel。
- `shared/src/data` 定义采集仓库接口、采集事件和读数模型。
- `shared/src@wasmJs` 将浏览器采集仓库接入 ViewModel，管理窗口共享并接收 OCR 结果。
- `webApp` 提供浏览器入口、页面样式和 Web OCR 脚本。

运行 `./kotlin build` 编译项目。
