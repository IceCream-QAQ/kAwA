# kAwA

[![NuGet 版本（含预览版）](https://img.shields.io/nuget/vpre/evil-kt.kAwA?logo=nuget&label=NuGet)](https://www.nuget.org/packages/evil-kt.kAwA)

**用 Kotlin 写 .NET 桌面界面。**

kAwA 为 [AwAUI](https://github.com/AwAUI/AwAUI) 提供 SwiftUI 风格的声明式 Kotlin DSL。界面、状态和交互逻辑都写在 Kotlin 里，由 [DotKt](https://github.com/tmyt/dotkt) 编译成 .NET 程序集。组件直接生成 AwAUI 节点，布局、输入和绘制由 AwAUI 负责。

[快速开始](#快速开始) · [NuGet 包](#nuget-包) · [控件图鉴](#控件图鉴) · [开发指南](docs/guide.md)

![星轨动效工作室的 macOS 窗口，左侧是带光环的杏色行星，右侧是配色和动效面板](docs/screenshots/studio.png)

[星轨动效工作室](samples/Studio.kt)里的星空、行星和光环都由 [Kotlin 画布](samples/OrbitArt.kt)绘制。行星跟随拖动改变位置，接收拖入的色块后切换配色，旋转和缩放则由弹簧动画驱动。

## 快速开始

在空目录里创建下面三个文件，就能从 NuGet 安装 kAwA 并运行一个桌面计数器。

安装 [.NET 10 SDK](https://dotnet.microsoft.com/download/dotnet/10.0) 和 **Java 21 或更高版本**。示例已在 .NET SDK 10.0.405 和 Java 21 上验证。按 [DotKt 的环境要求](https://github.com/tmyt/dotkt/blob/6ed5f06aca8823d487132f63b6a65fe3133c94f0/docs/user/getting-started.md)，构建机需要 .NET 10.0.12 或更新的 10.0 运行时。Java 只在编译 Kotlin 时使用。

### 1. 配置 DotKt 自建源

首次还原前，在项目目录创建 **`NuGet.Config`**。DotKt 的 SDK、编译工具链和标准库从[自建源](https://dotkt.utatane.dev/nuget/index.json)下载，kAwA 和 AwAUI 从 NuGet.org 下载。

```xml
<?xml version="1.0" encoding="utf-8"?>
<configuration>
  <packageSources>
    <clear />
    <add key="dotkt" value="https://dotkt.utatane.dev/nuget/index.json" />
    <add key="nuget.org" value="https://api.nuget.org/v3/index.json" />
  </packageSources>
  <packageSourceMapping>
    <packageSource key="dotkt"><package pattern="DotKt.*" /></packageSource>
    <packageSource key="nuget.org"><package pattern="*" /></packageSource>
  </packageSourceMapping>
</configuration>
```

已有项目请合并缺少的源和映射规则，保留原有配置。`<clear />` 会清除从上级配置继承的包源。

### 2. 引用核心库和桌面宿主

在同一目录创建 **`CounterApp.csproj`**。示例使用 DotKt 0.9.37 和 kAwA 0.1.0-preview.1，所有安装的 kAwA 模块应保持同一版本。

```xml
<Project Sdk="DotKt.Sdk/0.9.37">
  <PropertyGroup>
    <OutputType>Exe</OutputType>
    <TargetFramework>net10.0</TargetFramework>
  </PropertyGroup>
  <ItemGroup>
    <PackageReference Include="evil-kt.kAwA" Version="[0.1.0-preview.1]" />
    <PackageReference Include="evil-kt.kAwA.Hosting" Version="[0.1.0-preview.1]" />
  </ItemGroup>
</Project>
```

<details>
<summary>已有 DotKt 项目？用命令行添加两个包</summary>

配置好上面的包源后，在目标为 `net10.0` 的 DotKt 项目目录中执行以下命令。已有这两项引用的项目可直接跳到下一步。

```sh
dotnet package add evil-kt.kAwA --version 0.1.0-preview.1
dotnet package add evil-kt.kAwA.Hosting --version 0.1.0-preview.1
```

</details>

### 3. 编写计数器

创建 **`Main.kt`**。NuGet 包名以 `evil-kt.kAwA` 开头，Kotlin 代码使用 `awaui.kotlin` 导入。

```kotlin
import awaui.kotlin.*
import awaui.kotlin.hosting.*

class Counter : View() {
    private var count by state(0)

    override fun body() = ui {
        VStack(spacing = 16) {
            Text { "已点击 $count 次" }.font(Font.title).bold()
            HStack(spacing = 12) {
                Button("加一") { count++ }.expanded().height(40)
                Button("清零") { count = 0 }.expanded().height(40)
            }
        }.padding(24).fillWidth()
    }
}

fun main() {
    application {
        window("kAwA 计数器") {
            size(320, 160)
            content { Counter() }
        }
    }
}
```

### 4. 运行

在有图形桌面的机器上打开终端，进入项目目录，还原依赖并启动窗口。

```sh
dotnet restore
dotnet run --no-restore
```

点击「加一」，窗口里的数字随之变化。点击「清零」，数字回到 0。`state(0)` 保存组件状态，`Text { ... }` 订阅计数变化，直接更新已有的文本节点。

## NuGet 包

桌面计数器只需前两个包。其余模块可以按需添加。

| 包名 | Kotlin 导入 | 主要功能 |
| --- | --- | --- |
| [evil-kt.kAwA](https://www.nuget.org/packages/evil-kt.kAwA) | `awaui.kotlin.*` | 组件、状态、布局、手势、动画与绘图 |
| [evil-kt.kAwA.Hosting](https://www.nuget.org/packages/evil-kt.kAwA.Hosting) | `awaui.kotlin.hosting.*` | 桌面窗口、多窗口与离屏渲染 |
| [evil-kt.kAwA.Controls](https://www.nuget.org/packages/evil-kt.kAwA.Controls) | `awaui.kotlin.controls.*` | 表单控件、浮层、虚拟列表与网格 |
| [evil-kt.kAwA.DataGrid](https://www.nuget.org/packages/evil-kt.kAwA.DataGrid) | `awaui.kotlin.datagrid.*` | 可编辑、可排序的虚拟化表格 |
| [evil-kt.kAwA.Icons](https://www.nuget.org/packages/evil-kt.kAwA.Icons) | `awaui.kotlin.icons.*` | Lucide 图标与名称查找 |
| [evil-kt.kAwA.Style](https://www.nuget.org/packages/evil-kt.kAwA.Style) | `awaui.kotlin.style.*` | Kotlin CSS DSL、选择器与媒体查询 |
| [evil-kt.kAwA.Router](https://www.nuget.org/packages/evil-kt.kAwA.Router) | `awaui.kotlin.router.*` | URL 路由、嵌套布局与导航守卫 |
| [evil-kt.kAwA.Themes](https://www.nuget.org/packages/evil-kt.kAwA.Themes) | `awaui.kotlin.themes.*` | Fluent 主题、紧凑布局与配色 |
| [evil-kt.kAwA.Localization](https://www.nuget.org/packages/evil-kt.kAwA.Localization) | `awaui.kotlin.localization.*` | 多语言资源、复数规则与语言切换 |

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

[示例源码](samples) · [开发指南](docs/guide.md) · [技术验证](docs/verification.md) · [Apache 2.0](LICENSE) · [图标许可](src/AwAUI.Kotlin.Icons/LICENSE-Lucide)
