# kAwA 开发指南

[项目首页](../README.md) · [快速开始](#快速开始) · [打开交互窗口](#打开交互窗口) · [接入 DotKt 项目](#接入-dotkt-项目) · [本地打包](#本地打包)

## 组件与绑定

`kAwA` 是一个采用 SwiftUI 风格的实验性 Kotlin DSL。`ui` 直接构造 AwAUI 的 `Node`，`state` 返回原生 `State<T>`。组件生命周期、依赖追踪、列表协调、布局和绘制都交给 AwAUI。库、示例和测试均用 Kotlin 编写，无需 C# 桥接代码或 `.awaui` 文件。

```kotlin
import awaui.kotlin.*

class CountLabel(read: () -> Int) : KComponent<() -> Int>(read) {
    override fun body() = ui {
        Text { "Count: ${props()}" }
    }
}

class Counter : View() {
    private var count by state(0)
    private val negative by computed { count < 0 }

    override fun body() = ui {
        VStack(spacing = 16) {
            CountLabel { count }
                .font(Font.title)
                .foregroundColor { if (negative) Color.red else Color.green }
                .bold()

            HStack(spacing = 12) {
                Button("−") { count-- }
                Spacer()
                Button("+") { count++ }
            }
        }
        .padding(20)
    }
}
```

`CountLabel` 和 `Button` 可以直接并排写在布局里。`View` 将 AwAUI 的 `Build()` 转给 `body()`。例子里的 `Text { ... }` 和 `.foregroundColor { ... }` 分别在原生文本和样式绑定中读取状态，点击按钮只更新已有标签，父组件的 `body()` 只执行一次。

## 示例

| [计数器](../samples/Counter.kt) | [我的任务](../samples/Todo.kt) |
| --- | --- |
| ![计数器的首帧](counter.png) | ![我的任务的首帧](todo.png) |

### [控件图鉴](../samples/catalog/Catalog.kt)

![kAwA 控件图鉴](catalog.png)

十个页面共用 [Nova 风格的中性灰配色](../samples/catalog/Styles.kt)。图鉴把 [shadcn/ui 的 Neutral 主题](https://ui.shadcn.com/docs/theming) 映射到 AwAUI 控件的颜色变量，并参考 [Nova 的紧凑间距](https://ui.shadcn.com/docs/changelog/2025-12-shadcn-create)。右上角可切换主题和中英文，高对比度模式保留醒目的焦点和选中颜色。

山景默认使用「雾灰」，下拉框可切换青山、蔚蓝和晚霞。在「选择与操作」试试长按、菜单和折叠面板。在「导航与布局」中切换分栏、树节点和标签。三个数据页面都用一万条记录。虚拟网格可切换灰阶与彩色色卡，表格支持排序和编辑。

[图标页](../samples/catalog/IconGallery.kt) 支持搜索、尺寸预览、反色和返回。可用 `--route=/icons` 打开图标库，或用 `--route=/icons/search` 直达某个图标。[文本编辑](../samples/catalog/TextPage.kt) 的路径为 `/text`，[窗口与标题栏](../samples/catalog/WindowPage.kt) 为 `/window`。其他页面是 `/sliders`、`/choices`、`/layout`、`/list`、`/grid`、`/table` 和 `/theme`。

![图鉴中的 Lucide 图标](icons.png)

### [星轨动效工作室](../samples/Studio.kt)

![星轨动效工作室的首帧](studio.png)

点选配色或把色块拖到星空中，拖动行星调整位置。双击星空或点击 **播放动画** 让行星倾斜。点击 **动效** 可选择 **弹性** 或 **平滑**。点击 **详情** 进入配色页，点击 **返回** 回到编辑器。**玩法说明**、**关于**、**重置** 分别演示对话框、锚定浮层和确认框。

## 快速开始

需要 Java 21+、.NET 10 SDK 和系统字体。仓库的 [global.json](../global.json) 选择 SDK 10.0.405，允许同一功能带的更新补丁。项目使用 DotKt.Sdk 0.9.37、AwAUI 0.3.8，目标为 `net10.0`。构建时用 Java 运行 Kotlin 前端，生成的应用运行时使用 .NET。

```bash
git clone https://github.com/IceCream-QAQ/kAwA.git
cd kAwA
./scripts/verify.sh
```

脚本会按锁文件还原依赖，构建 [解决方案](../kAwA.slnx)，运行自动化检查，并将四个示例的首帧写到 `artifacts/` 下的 `counter.png`、`todo.png`、`studio.png` 和 `catalog.png`。脚本还会直接打开图鉴的文本、窗口和图标页面，分别保存 `catalog-text.png`、`catalog-window.png` 和 `catalog-icons.png`。默认使用 AwAUI Headless 和软件渲染，无需桌面或 Xvfb。中文界面优先使用苹方、冬青黑体、微软雅黑或 Noto Sans CJK SC。Debian 和 Ubuntu 上推荐安装 `fonts-noto-cjk` 和 `fonts-dejavu-core`。

也可以在仓库根目录逐步执行。测试是一个使用 Kotlin `check` 的可执行程序，断言失败时返回非零退出码。

```sh
dotnet restore --locked-mode
dotnet build --no-restore
dotnet run --project tests --no-build
dotnet run --project samples --no-build -- counter counter.png
dotnet run --project samples --no-build -- todo todo.png
dotnet run --project samples --no-build -- studio studio.png
dotnet run --project samples --no-build -- catalog catalog.png
```

首次还原需要访问 [DotKt 包源](https://dotkt.utatane.dev/nuget/index.json) 和 [nuget.org](https://api.nuget.org/v3/index.json)。包源映射见 [NuGet.Config](../NuGet.Config)。每个项目都有 `packages.lock.json`，无需单独编译上游框架。

## 打开交互窗口

在有桌面会话的环境中完成 Debug 构建后运行以下任一命令。

```sh
dotnet run --project samples --no-build -- counter --window
dotnet run --project samples --no-build -- todo --window
dotnet run --project samples --no-build -- studio --window
dotnet run --project samples --no-build -- studio --window --gpu
dotnet run --project samples --no-build -- catalog --window --gpu
dotnet run --project samples --no-build -- catalog --window --gpu --route=/icons
dotnet run --project samples --no-build -- catalog --window --gpu --route=/text
dotnet run --project samples --no-build -- catalog --window --gpu --route=/window
```

- **计数器** 用 `Grid` 排列两个 `StepButton` 自定义组件，支持增减和复位，负数显示为红色。可在 [绑定测试](../tests/Checks.kt) 中查看组件构建次数和元素身份断言。
- **我的任务** 输入标题后按回车或点击 **添加任务**。空白输入会禁用添加按钮，添加后焦点回到输入框。任务支持完成、撤销和删除。点击一项的 **删除**，再点击 **反转顺序**，可以看到删除确认按钮随原任务一起移动。这是稳定 Key 保留组件局部状态的例子。

[宿主](../src/AwAUI.Kotlin.Hosting/Application.kt) 显式注册平台后端，由 AwAUI 0.3.8 自动选择当前系统的实现和默认文本引擎。四个示例均可在 `--window` 后传入 `--gpu`。控制台会打印实际渲染后端。Linux 可用 `AWAUI_LINUX_BACKEND=x11` 或 `wayland` 选择后端。本版已在 macOS arm64 上验证原生窗口，初版也验证过 Linux X11。

Linux 上可选运行 `./scripts/x11-smoke.sh`。需要 `xvfb`、`xauth` 以及可导入 `Xlib` 的 Python 3。测试在独立的 Xvfb 显示器中启动两个窗口，发送点击，检查像素变化，再请求关闭。

## 接入 DotKt 项目

| NuGet 包 ID | Kotlin 包 | 用途 |
| --- | --- | --- |
| [evil-kt.kAwA](../src/AwAUI.Kotlin/AwAUI.Kotlin.csproj) | `awaui.kotlin` | `View`、`KComponent<P>`、状态委托、布局、导航、浮层、动画、绘图和链式样式 |
| [evil-kt.kAwA.Hosting](../src/AwAUI.Kotlin.Hosting/AwAUI.Kotlin.Hosting.csproj) | `awaui.kotlin.hosting` | 可选的 `application`、`window`、`headless` 和 `saveFrame` |
| [evil-kt.kAwA.Controls](../src/AwAUI.Kotlin.Controls/AwAUI.Kotlin.Controls.csproj) | `awaui.kotlin.controls` | 标准控件、虚拟列表和虚拟网格 |
| [evil-kt.kAwA.DataGrid](../src/AwAUI.Kotlin.DataGrid/AwAUI.Kotlin.DataGrid.csproj) | `awaui.kotlin.datagrid` | 可排序和编辑的虚拟化表格 |
| [evil-kt.kAwA.Icons](../src/AwAUI.Kotlin.Icons) | `awaui.kotlin.icons` | Lucide 图标、名称查找与延迟缓存 |
| [evil-kt.kAwA.Style](../src/AwAUI.Kotlin.Style) | `awaui.kotlin.style` | 类型化内联样式、选择器、CSS 变量与媒体查询 |
| [evil-kt.kAwA.Router](../src/AwAUI.Kotlin.Router) | `awaui.kotlin.router` | URL 路由、嵌套布局、分支栈和守卫 |
| [evil-kt.kAwA.Themes](../src/AwAUI.Kotlin.Themes/AwAUI.Kotlin.Themes.csproj) | `awaui.kotlin.themes` | Fluent 主题、紧凑模式和配色变量 |
| [evil-kt.kAwA.Localization](../src/AwAUI.Kotlin.Localization/AwAUI.Kotlin.Localization.csproj) | `awaui.kotlin.localization` | 多语言、消息格式与外部语言资源 |

可参照 [Samples.csproj](../samples/Samples.csproj) 使用 `ProjectReference`。构造节点只需核心库，启动窗口或保存首帧时再引用宿主。入口见 [Main.kt](../samples/Main.kt)。

### 自定义组件

无参数组件继承 `View`。需要外部数据或回调时继承 `KComponent<P>`，将输入放进不可变的 Props，每次通过 `props` 读取当前值。局部状态保存在组件实例上。示例见 [StepButton](../samples/Counter.kt) 和 [Composer、TaskRow](../samples/Todo.kt)。

```kotlin
Composer { add(it) }
    .id("composer")
    .fillWidth()

ScrollView(spacing = 10) {
    ForEach(tasks, key = Task::id) { task ->
        TaskRow(task, { setDone(task.id, !task.done) }, { remove(task.id) })
            .padding(12)
            .background(Color.white)
            .cornerRadius(14)
    }
}
```

- **插入位置**　在 `ui`、布局或按钮的内容块中构造组件，构造器会把它加入当前线程上最内层的布局。直接构造即会插入，即使把结果赋给局部变量也是如此。块外构造的组件可以作为独立根节点，或用 `node(existing)` 插入。原生 AwAUI 节点也支持 `node(...)`。
- **样式与事件**　链式调用保留接收者类型，父组件的设置作用于子组件新构建的根元素。单根组件不额外嵌套布局。多根组件需要统一设置样式或事件时，DSL 会为它们生成一个纵向容器。`.key()` 始终标记组件本身。`.disabled { ... }` 适用于按钮和输入框根节点，`.onSubmit { ... }` 需要输入框根节点。
- **列表**　`ForEach` 每项返回一个根节点。多个同级节点可用 `ui { ... }` 分组。使用同级内唯一、稳定的 Key，更新时替换集合。重排时 AwAUI 保留对应实例的局部状态。

### 核心 DSL

| 功能 | 写法 |
| --- | --- |
| 状态和派生值 | `var count by state(0)`、`val negative by computed { count < 0 }` 直接使用 AwAUI 的 `State` 和 `Computed`。 |
| 绑定 | `Text { "$count" }`、`.background { ... }`、`.foregroundColor { ... }`、`.opacity { ... }`、`.classes { ... }`、`.css { ... }` 会在原生绑定中读取状态。`Text("$count")`、输入框的取值和 `.disabled { ... }` 在构建视图时读取。 |
| 布局 | `VStack`、`HStack`、`Spacer`、`ScrollView`、`Grid(columns = 2, spacing = 12)`、`ZStack(Alignment.bottomEnd)`。 |
| 按钮内容 | `Button(action = { save() }) { HStack { Image("save.png").size(16); Text("Save") } }`。 |
| 输入 | `TextField("Title", ::draft).onSubmit { save() }`、`SecureField("Password", ::password)`、`TextEditor("Notes", ::notes)` 支持双向绑定，也可用 `TextField("Title", draft) { draft = it }` 手动回写。 |
| 文本和图像 | `SelectableText("Copy")`、`RichText { Span("Hello ").bold(); Span("world") }`、`Image(path)` 和 `Svg(markup)`。 |
| 交互 | `.onTapGesture { ... }`、`.onHover { ... }`、`.onFocusChange { ... }` 和 `.accessibilityLabel("Save")`。用 `val field = ref()`、`.ref(field)` 和 `field.Current?.Focus()` 管理焦点。 |
| 生命周期 | 覆写 `onAppear()`、`onDisappear()`。在 `body()` 中按稳定顺序调用 `effect(key) { ... }`，用 `onDispose { ... }` 注册依赖变化和卸载时的清理。 |

内联 CSS 和绑定按调用顺序组合，同名属性以后写的为准。要给内外两层设置不同背景或边距，请显式嵌套布局。复用样式可参考 [Styles.kt](../samples/Styles.kt) 中的扩展函数。

### 文本编辑、选区与高亮

文本和输入控件使用 UTF-16 下标，范围包括起点、排除终点。`ref()` 在组件上保留对已挂载元素的引用。输入框的 `select` 会先请求焦点，只读文字则使用所在窗口的选区，支持跨段落选择。

```kotlin
private val editor = ref()
private var note by state("河流穿过山谷")
private var composing by state(false)
private var showCaret by state(false)

override fun body() = ui {
    VStack {
        TextEditor("手记", ::note).ref(editor)
            .onCompositionStart { composing = true }
            .onCompositionEnd { composing = false }
        Button("定位末尾") { showCaret = editor.select(note.length, note.length) }
            .disabled { composing }
        Popup(::showCaret, anchor = { editor.caretRect() }) { Text("插入位置") }
    }
}
```

`.onCompositionUpdate` 的 `Data` 是当前组字内容。`.onSelectionChange` 提供输入框的选区范围和文字。`.onCopy`、`.onCut`、`.onPaste` 接收原生剪贴板事件，可用 `PreventDefault()` 取消默认操作。鼠标双击使用 `.onDoubleClick`，触摸手势继续使用 `.onDoubleTapGesture`。

`.highlight(0, 2, Color.green, Color.white)` 标记一段文字。`.highlights(listOf(...))` 批量设置 `Highlight`，传空列表可清除。颜色使用十六进制字面量。持久高亮与临时选区互相独立，见[查找与选区示例](../samples/catalog/TextPage.kt)。

[Popup](../src/AwAUI.Kotlin.Controls/Popup.kt) 位于 `awaui.kotlin.controls`。锚点可用元素引用、窗口坐标下的 `AwAUI.Rect` 或返回可空矩形的函数。零宽光标和单点都有效，返回 `null` 会暂时隐藏浮层。选区定位可以使用 `Root?.Selection?.GetSelectionBounds()`。浮层默认保留编辑焦点，按 Esc 或点击外部会回写显示状态。

### 手势与滚动

[Interaction.kt](../src/AwAUI.Kotlin/Interaction.kt) 把双击、长按和平移接到 AwAUI 的手势识别器。`.onDrag { ... }` 接收 `PanEvent`，`Delta` 表示增量，`Total` 表示总位移。跨控件拖放用 `.draggable { ... }` 提供 `DataTransfer`，用 `.onDrop(accept = { ... }) { ... }` 接收复制操作。可用 `.onKeyDown` 处理键盘事件。

```kotlin
ZStack(Alignment.bottomEnd) {
    Image("avatar.png").size(64).clipShape(Circle)
    Circle().size(16).fill(Color.green).border(Color.white, 2)
}
.onDoubleTapGesture { openProfile() }
.onLongPressGesture { showMenu = true }
```

把 `private val scroll = scrollController()` 放在组件实例上。在 `ScrollView(scroll) { ... }.onScroll { ... }` 中使用它，可以调用 `scroll.scrollTo(0.0)` 回到开头，或调用 `scroll.scrollIntoView(element)` 定位元素。默认滚动跨帧完成，直接跳转用 `animated = false`。

### 上下文与导航

[Studio.kt](../samples/Studio.kt) 演示了如何让编辑页和详情页共享同一个会话。内部同类型的环境值优先。页面工厂在导航时创建组件，返回时保留上一页的局部状态。

```kotlin
Environment(session) {
    NavigationStack(initial = "editor") {
        route("editor") { Editor() }
        route<Int>("palette") { PalettePage(it) }
    }
}
```

在子组件的 `body()` 中用 `val session = environment<Session>()` 和 `val nav = navigator` 读取环境与导航器。按钮可以调用 `nav.push("palette", session.selected)`，其返回的原生任务在目标页面 `nav.pop(result)` 后完成。另有 `goBack()`、`replace()` 和 `popToRoot()`。

### Lucide 图标

导入 `awaui.kotlin.icons.*`。静态图标可以用 Kotlin 属性，来自配置或用户输入的名字先用 `Icons.find(name)` 检查。后者在未找到时返回 `null`。确定名称有效时可以用 `Icons[name]` 或 `Icon("search")`。

```kotlin
HStack(spacing = 8) {
    Icon(Icons.Search).size(18).foregroundColor(Color.secondary)
    Text("搜索")
    Icon(Icons.Bell, label = "新通知").size(18)
}
```

`Icon` 返回原生 SVG 节点，随文字颜色变化。带标签的图标使用图像角色，其余图标是装饰元素。图鉴中的 [图标页](../samples/catalog/IconGallery.kt) 用 `Icons.names` 和虚拟网格浏览 1,878 个不同图形。输入名称可筛选，按回车打开首项。在详情页调整大小，底部的 Kotlin 用法同步更新。

`evil-kt.kAwA.Icons` 使用 [Lucide](https://lucide.dev/guide/packages/lucide-static) 1.56.0 的 SVG，复用 AwAUI 的精选图标。2,143 个文件名包含 265 个别名，同一图形按需解析并共享缓存。图标数据和 [许可](../src/AwAUI.Kotlin.Icons/LICENSE-Lucide) 已入库，正常构建不调用 npm。仅当需要重新生成时执行以下命令。

```sh
npm pack lucide-static@1.56.0 --ignore-scripts --pack-destination /tmp
python3 scripts/generate-icons.py /tmp/lucide-static-1.56.0.tgz
```

### Kotlin CSS DSL

导入 `awaui.kotlin.style.*`。在原生元素和自定义 `View` 上使用 `.style`，用 `.bindStyle` 让状态变化只更新内联声明。支持 `px`、`em`、`rem`、`percent`、`auto`、颜色、间距、边框和 Flex 布局等。用 `set(property, value)` 补充 AwAUI 支持的其他 CSS 属性。

```kotlin
Text("标题").style {
    fontSize = 18.px
    fontWeight = 600
    padding(horizontal = 12.px, vertical = 8.px)
    borderRadius = 8.px
    background = Color.white
    hover { color = Color.blue }
}.bindStyle {
    width = if (expanded) 100.percent else 160.px
}
```

`styleSheet` 生成可以传给宿主 `styleSheet(...)` 或 `headless(...)` 的 CSS 文本。内联的 `hover` 和 `focus` 使用元素事件与原生绑定，样式表的伪类和媒体查询由 CSS 引擎处理。标准控件可通过 `.css(declarations { ... })` 接收类型化声明，或用样式表统一设置。图鉴的中性灰主题见 [Styles.kt](../samples/catalog/Styles.kt)。

```kotlin
val styles = styleSheet {
    rule(":root") { token("--accent", "#171717") }
    rule(".action") {
        color = colorVar("--accent")
        border(1.px, Color("#dedede"))
        hover { background = Color("#f5f5f5") }
        disabled { opacity = 0.5 }
    }
    media("(prefers-color-scheme: dark)") {
        rule(":root") { token("--accent", "#fafafa") }
    }
}
```

### URL 路由

`evil-kt.kAwA.Router` 在 [AwAUI.Router](https://github.com/AwAUI/AwAUI/blob/f55664328f89284358560378fc9c0b763b7dd84c/docs/router.md) 上提供配置式路由。导入 `awaui.kotlin.router.*`，在组件字段中构造一个路由器。用 `RouterView(routes)` 挂载，在布局组件里用 `RouterOutlet()` 插入当前页面。在拥有者卸载时调用 `routes.Dispose()`。原有的 `NavigationStack` 仍可独立使用。

```kotlin
val routes = router {
    initial = "/"
    guard {
        if (FullPath == "/private" && !signedIn) redirect("/login") else allow()
    }
    shell(layout = { MainLayout() }) {
        page("/") { Home() }
        page("/login") { Login() }
        page("/private") { Settings() }
        page("/users/{id:int}", name = "user") {
            UserPage(int("id"), query("tab"))
        }
        redirect("/old", "/")
        notFound { MissingPage() }
    }
}
```

- `useRouter()` 获取最近的路由器。`useRoute()` 订阅当前前台快照。页面工厂中的 `param`、`int`、`query` 读取本次进入的参数。普通页面默认在参数变化时新建实例，需要复用时传入 `reuseOnParamChange = true` 并读取响应式快照。
- `go` 和 `replace` 支持路径或实现 `Route` 的对象。`routes.location("user", mapOf("id" to 42), mapOf("tab" to "info"))` 可按名称构造地址。使用 `RouterLink("/login") { Text("登录") }` 创建链接。
- `push` 返回原生结果任务，`pop(result)` 回传结果。用户返回调用 `back()`，会走原生离开检查。内存历史中的相邻重复 URL 会被跳过。
- `statefulShell` 与 `branch` 建立独立分支栈，分支默认复用已访问页面。异步 `lazyPage` 接收原生取消令牌并返回 `ValueTask1<Component>`。路由器还支持 `loading` 和 `errorPage`。本模块不扫描 Kotlin 文件生成路由。

详见 [图鉴路由与布局](../samples/catalog/Catalog.kt) 和 [路由测试](../tests/RouterChecks.kt)。

### 浮层与动画

```kotlin
Button("重置") { showReset = true }
    .alert("重置场景？", ::showReset) {
        Button("取消") { showReset = false }
        Button("重置") { session.reset() }
    }

Canvas(version = selection) { planet(palette) }
    .size(294)
    .scaleEffect { if (expanded) 1.13 else 0.96 }
    .rotationEffect { if (expanded) 42.0 else 0.0 }
    .animation(Animation.spring())
    .offset({ x }, { y })
```

- `Dialog`、`Sheet`、`.sheet`、`.alert` 和 `.popover` 使用原生 `Portal`。支持点击背景、Esc 关闭和 Tab 焦点循环，卸载时解除滚动锁并尝试恢复焦点。警示框内的按钮触发后自动关闭。`.tooltip("...")` 只在悬停时显示，不接管焦点。
- `.animation(...)` 对前面绑定的缩放、旋转、偏移和 `.opacityEffect { ... }` 做插值。示例把拖动偏移放在动画之后，让拖动立即跟手。可选 `Animation.spring()`、`Animation.linear(seconds)` 和 `Animation.easeInOut(seconds)`。普通 CSS 颜色和 `.opacity { ... }` 绑定独立更新。
- `Canvas` 以内容框左上角为原点，提供矩形、圆、线段、路径填充、描边与圆形裁剪。绘制数据改变时更新 `version`。看 [OrbitArt.kt](../samples/OrbitArt.kt) 中如何用前后两段弧线和圆形裁剪绘制行星。
- `GpuViewport(surface)` 和 `NativeViewHost(handle)` 接收调用方提供的 AwAUI `GpuSurface` 和 `NativeViewHandle`，可用尾随闭包设置原生属性和回调。调用方负责底层资源的生命周期。

### 应用入口

```kotlin
import awaui.kotlin.hosting.*

fun main() {
    check(application {
        name = "星轨动效工作室"
        renderer(Renderer.GPU)
        styleSheet(css)
        onHostCreated { println(it.BackendName) }
        window {
            size(860, 560)
            minSize(752, 520)
            resizable = true
            content { Studio() }
        }
    } == 0)
}
```

默认使用 `Renderer.Software`。GPU 模式先注册平台，再由 AwAUI 选择可用后端。上例的 `css` 和 `Studio` 来自示例工程。也可以传入自定义 `RenderBackend`。用 `fonts { ... }` 配置字体集合，`devTools { ... }` 启用调试工具，`singleInstance("app.id") { ... }` 接收再次启动的参数。可以声明多个 `window`，第一扇是主窗口，最后一扇关闭时退出。旧入口 `window(root, title, size, css)` 继续可用。

### 窗口与标题栏

`window { ... }` 可设置 `decorations`、`backdrop`、`cornerPreference`、`windowTheme`、`topmost` 和 `resizable`。窗口样式使用 `AwAUI.Platform` 的原生枚举。窗口显示后无法更改装饰模式，图鉴通过 `Window.openWindow` 创建独立的子窗口来预览配置。用 `.windowRegion(WindowRegion.caption)` 标记自绘标题栏，按钮等交互区域可单独标记为 `client` 或 `close`。

平台能力以窗口的 `Capabilities` 为准。[窗口示例](../samples/catalog/WindowPage.kt) 会按平台禁用不支持的选项。在离屏模式下没有桌面父窗口，仍可预览布局。

### 标准控件与 Fluent 主题

AwAUI 0.3.8 在没有应用主题声明时自动安装 Fluent。计数器、任务和星轨使用自己的样式，在示例入口通过 `AppTheme.Use(AppTheme.None)` 退出默认主题。图鉴沿用 Fluent，并在 Kotlin 样式表中覆盖色值。

引用 `evil-kt.kAwA.Controls` 和 `evil-kt.kAwA.Themes`，导入 `awaui.kotlin.*`、`awaui.kotlin.controls.*` 和 `awaui.kotlin.themes.*`。在 `application` 里调用 `theme(Theme.system)`。离屏渲染时使用 `headless(root, size, css, { it.theme() }) { host, platform -> ... }`。用 `Root!!.theme(Theme.dark)` 切换当前窗口，`Theme.light`、`Theme.system` 和 `Theme.highContrast` 可分别选择浅色、跟随系统和高对比度。用 `Root!!.compact(true)` 启用紧凑布局。`ThemeColors` 可定制强调色、背景、表面和文字颜色。

```kotlin
class Settings : View() {
    private var enabled by state(true)
    private var volume by state(60.0)
    private var quality by state("high")

    override fun body() = ui {
        Form {
            Section("播放设置") {
                Toggle("启用声音", ::enabled)
                Slider(::volume, range = 0.0..100.0).fillWidth()
                Picker("音质", ::quality) {
                    option("high", "高")
                    option("normal", "标准")
                }
            }
        }
    }
}
```

- [基础控件](../src/AwAUI.Kotlin.Controls/Controls.kt) 还包括 `CheckBox`、`RadioButton`、`RepeatButton`、`ProgressView`、`Menu` 和 `DisclosureGroup`。
- [集合与导航](../src/AwAUI.Kotlin.Controls/CollectionViews.kt) 包含 `List`、`TabView`、`TreeView`、`NavigationSplitView`、`LazyVStack` 和 `LazyGrid`。控件返回原生类型，可继续设置原生属性。
- 上游 `Control` 继承自 `Component`。请在使用标准控件和表格样式的文件里导入 `awaui.kotlin.controls.*`，以使用专门的 `.id()`、`.classes()`、`.ref()` 和尺寸、字体、颜色等扩展。它们写入控件的原生 Props。动态样式在构建时读取值。

### 翻译与语言切换

导入 `awaui.kotlin.localization.*`。用 `locale(messages)` 在应用入口提供翻译，或用 `Localization(messages) { ... }` 限定子树。子视图可用 `tr("title")`、`tr("hello", name)` 和 `plural("items", count)`。管理器支持多窗口共享，最后一个使用者退出后由创建方调用 `Dispose()`。

```kotlin
val messages = translations("zh-CN", fallback = "en-US") {
    json("zh-CN", """{"title":"控件图鉴","hello":"你好，{0}"}""")
    strings("en-US", mapOf("title" to "Control gallery", "hello" to "Hello, {0}"))
}

messages.locale("en-US")
```

[语言资源](../src/AwAUI.Kotlin.Localization/Translations.kt) 支持内存字符串、JSON、XML 和 PO。按目录加载的 `jsonDirectory`、`xmlDirectory`、`poDirectory` 默认文件名为 `{culture}.json`、`strings.{culture}.xml` 和 `{culture}.po`。可选 `watch = true`。图鉴的实际双语文本见 [Messages.kt](../samples/catalog/Messages.kt)。

### 虚拟列表、网格与表格

```kotlin
LazyVStack(rows, key = Station::id, itemHeight = 48.0) { row ->
    Text(row.name)
}.height(360)

LazyGrid(rows, columns = 3, key = Station::id, itemHeight = 90.0, spacing = 12) { row ->
    Text(row.name)
}.height(360)

Table(rows, key = Station::id) {
    column("编号", Station::id).width(90).sortable()
    editableColumn("名称", Station::name).flex().sortable()
    column("操作") { row -> Button("查看") { open(row) } }.width(100)
}.height(400)
```

表格另需导入 `awaui.kotlin.datagrid.*`。属性列通过 `DataGridTextColumn.Create` 和 `DataGridCheckBoxColumn.Create` 把 Kotlin 属性引用转换成强类型读写委托，无需按字符串查找 CLR 属性。`editableColumn` 和 `checkColumn` 需要可写的属性引用。点击列标题排序，选中可编辑单元格后按回车或 F2 编辑，回车提交，Esc 取消。列表、网格和表格接收内存中的数据集合，将行引用交给原生控件，按可见区域及其附近范围创建节点。滚出视口的行会卸载，持久状态应放在数据对象中。完整示例见 [DataPages.kt](../samples/catalog/DataPages.kt)。

## 本地打包

完成还原后，在仓库根目录用 Bash 执行以下命令，生成核心库、宿主和七个可选模块的开发版 NuGet 包。示例和测试不参与打包。

```bash
dotnet pack kAwA.slnx -c Release --no-restore -p:PackageOutputPath="$PWD/artifacts/packages"
```

在消费项目的 NuGet 配置中把 `artifacts/packages` 的绝对路径添加为本地源，并将 `evil-kt.kAwA` 与 `evil-kt.kAwA.*` 映射到该源。`DotKt.*` 仍从 [DotKt 源](../NuGet.Config) 还原。在使用 `DotKt.Sdk` 的项目中添加以下引用。

```xml
<ItemGroup>
  <PackageReference Include="evil-kt.kAwA" Version="[0.1.0-dev]" />
  <PackageReference Include="evil-kt.kAwA.Hosting" Version="[0.1.0-dev]" />
</ItemGroup>
```

只用核心 DSL 时可以省略第二项。按需添加同版本的 `evil-kt.kAwA.Controls`、`evil-kt.kAwA.Themes`、`evil-kt.kAwA.Localization`、`evil-kt.kAwA.DataGrid`、`evil-kt.kAwA.Icons`、`evil-kt.kAwA.Style` 和 `evil-kt.kAwA.Router`。DotKt 会根据包内的 DLL 在消费端生成编译引用所需的 KLIB。

## 验证与许可

[技术验证报告](verification.md) 记录了版本、组件复用机制、跨程序集调用、自动化测试、已知限制和最小复现。

kAwA 使用 [Apache License 2.0](../LICENSE)。DotKt 与 AwAUI 由各自项目维护，遵循各自的许可证。
