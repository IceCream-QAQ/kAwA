# kAwA

**用 Kotlin 写 .NET 桌面界面。**

kAwA 为 [AwAUI](https://github.com/AwAUI/AwAUI) 提供 SwiftUI 风格的声明式 Kotlin DSL。界面、状态和交互逻辑都写在 Kotlin 里，由 [DotKt](https://github.com/tmyt/dotkt) 编译成 .NET 程序集。组件直接生成 AwAUI 节点，布局、输入和绘制由 AwAUI 负责。

![星轨动效工作室的 macOS 窗口，左侧是带光环的杏色行星，右侧是配色和动效面板](docs/screenshots/studio.png)

[星轨动效工作室](samples/Studio.kt)里的星空、行星和光环都由 [Kotlin 画布](samples/OrbitArt.kt)绘制。行星跟随拖动改变位置，接收拖入的色块后切换配色，旋转和缩放则由弹簧动画驱动。

## 组件与状态

自定义组件和内置控件共用一套布局、样式和事件 API。组件可以保留自己的状态，也可以接收父组件传来的数据和回调。

- [计数器](samples/Counter.kt)里的加减按钮是自定义组件。计数变化时，AwAUI 直接更新数字和颜色，父组件只构建一次。
- [我的任务](samples/Todo.kt)里的每行任务独立管理删除确认状态。即使整个列表反转，打开的确认框仍跟着原来那条任务。

## 控件图鉴

[控件图鉴](samples/catalog)的十个页面共用一套路由和一份用 [Kotlin CSS DSL](samples/catalog/Styles.kt) 编写的样式表。切换主题或中英文时，山景的配色、光照和飞鸟等设置都会保留。

<picture>
  <source media="(prefers-color-scheme: dark)" srcset="docs/screenshots/catalog-dark.png">
  <img src="docs/screenshots/catalog-light.png" alt="控件图鉴中的山谷预览，右侧的开关、滑块和下拉框实时控制画面">
</picture>

| [文本编辑](samples/catalog/TextPage.kt) | [窗口与标题栏](samples/catalog/WindowPage.kt) |
| :--- | :--- |
| ![在山谷手记中搜索并选中文字，浮层跟随选区](docs/screenshots/text.png) | ![窗口设置和当前平台支持的窗口能力](docs/screenshots/window.png) |
| 输入法组字、选区和剪贴板事件实时显示。搜索高亮独立于当前选区。 | 预览窗口沿用山景设置，支持系统标题栏、扩展标题栏和无边框模式。 |

| [Lucide 图标库](samples/catalog/IconGallery.kt) | [虚拟网格](samples/catalog/DataPages.kt) |
| :--- | :--- |
| ![按 cloud 筛选出的 22 个 Lucide 图标](docs/screenshots/icons.png) | ![深色主题下的三列彩色色卡网格](docs/screenshots/grid.png) |
| 1,878 个图标支持按名称搜索。查看详情再返回时，搜索结果仍然保留。 | 一万张色卡按可见区域加载。同一组数据也能以列表或可排序、可编辑的表格呈现。 |

## 项目状态

kAwA 目前处于实验阶段，基于 AwAUI 0.3.8，面向 .NET 10。桌面宿主支持多窗口、软件渲染和 GPU 渲染，也支持离屏绘制与交互测试。以上截图来自 macOS 上使用 Metal 渲染的实际窗口。

核心库的 NuGet 包名为 `evil-kt.kAwA`，宿主、控件等[八个扩展模块](docs/guide.md#接入-dotkt-项目)共用 `evil-kt.kAwA.` 前缀。Kotlin 包名以 `awaui.kotlin` 开头。

[示例源码](samples) · [开发指南](docs/guide.md) · [技术验证](docs/verification.md) · [Apache 2.0](LICENSE) · [图标许可](src/AwAUI.Kotlin.Icons/LICENSE-Lucide)
