# kAwA 技术验证

## 结论

**计数器、我的任务、星轨动效工作室和控件图鉴直接使用 AwAUI 的原生节点、组件与响应式依赖追踪。** Kotlin DSL 负责声明语法、组件参数适配、浮层交互、动画插值和应用入口。核心库、宿主、可选模块、示例和测试均由 DotKt 从 Kotlin 构建。直接继承 `AwAUI.UI.Component` 能进入框架原有的协调、依赖追踪、生命周期和渲染路径。无需 C# shim、标记编译器、Kotlin 虚拟节点树、额外的 Diff、状态引擎或 Compose Runtime，也无需为了运行 UI 自建 MVVM。

“只封装语法”有两处容易遗漏的工作。第一，带参数的 Kotlin 组件要实现 AwAUI 通常交给生成器的 Props 协议。第二，DotKt 构建的桌面程序要主动执行平台注册。两处均能用 Kotlin 完成。应用仍需决定数据如何更新、哪些输入参与相等比较、哪些 Key 能代表稳定身份。MVVM 可作为业务层选项，实验没有评估大型应用的数据组织方式。

## 版本与证据

通过 NuGet 包的 `.nuspec` 提取源码提交，按对应提交查阅源码。kAwA 使用已发布的 DotKt 和 AwAUI 包，构建时不依赖上游源码或定制的编译器。版本可从 [global.json](../global.json)、[Directory.Build.props](../Directory.Build.props) 和各工程的 `packages.lock.json` 复核。

| 项目 | 本次使用 |
| --- | --- |
| DotKt.Sdk、DotKt.Toolchain、DotKt.Stdlib | 0.9.37，SDK 与工具链元数据标有 Kotlin 2.4.21，[6ed5f06](https://github.com/tmyt/dotkt/tree/6ed5f06aca8823d487132f63b6a65fe3133c94f0) |
| AwAUI.UI、Headless、Desktop 各平台及其 AwAUI 传递包 | 0.3.8，[9062ca0](https://github.com/AwAUI/AwAUI/tree/9062ca023bb65551da961185d8ce5f049c9c63c0) |
| 初版验证环境 | Debian 13 x86-64，OpenJDK JRE 21.0.13，无 `javac`，.NET SDK 10.0.405，Runtime 10.0.16，目标 `net10.0` |
| SwiftUI 风格 DSL 验证环境 | macOS 15.4 arm64，Java 21，.NET SDK 10.0.405，Runtime 10.0.16，目标 `net10.0`。示例与测试用 Debug，独立 NuGet 消费工程用 Release |
| 平台及渲染 | AwAUI Headless 使用软件渲染器。macOS AppKit 验证了 Software 和 GPU (Metal) 两种后端。初版的 Linux X11 验证在独立 Xvfb 上运行 |

DotKt [安装说明](https://github.com/tmyt/dotkt/blob/6ed5f06aca8823d487132f63b6a65fe3133c94f0/docs/user/getting-started.md)、[互操作说明](https://github.com/tmyt/dotkt/blob/6ed5f06aca8823d487132f63b6a65fe3133c94f0/docs/user/using-dotnet-from-kotlin.md) 和 [支持清单](https://github.com/tmyt/dotkt/blob/6ed5f06aca8823d487132f63b6a65fe3133c94f0/docs/user/supported-features.md) 是选型依据。构建机需要 Java 21+ 运行 Kotlin 前端，工具链要求 .NET 10.0.12 或更高的 10.0 补丁版本。使用 JRE 即可。这里没有验证 `net11.0`。

## Kotlin 与 AwAUI 的边界

文中保留了初次验证时指向 AwAUI 0.2.19 的源码链接和复现记录。当前版本的兼容性回归使用上表中的 0.3.8。

| 功能 | 复用和封装方式 |
| --- | --- |
| UI 描述 | [Dsl.kt](../src/AwAUI.Kotlin/Dsl.kt) 的 `ui` 直接返回原生 `Fragment(NodeList)`，每一层作用域向原生列表追加节点。`Node` 是封闭基类，实际实例化 `Div`、`Text`、`Button`、`Input` 等具体子类。`node` 保留传入的对象引用。同步内容块在当前线程保存最内层的 `UiScope`，进入下一层时切换，在 `finally` 中恢复。`View` 构造器在作用域内自动插入当前实例，作用域外构造的实例可以独立挂载。 |
| 布局与样式 | `HStack`、`VStack`、`ScrollView` 和 `Spacer` 用 Flex CSS 描述 `Div`。`Grid` 和 `ZStack` 复用 CSS Grid。[Style.kt](../src/AwAUI.Kotlin/Style.kt) 的扩展函数在同一节点上写入 `Id`、`Key`、`ClassValue` 和 `StyleValue`，并返回原类型。动态 CSS 和类名绑定按声明顺序组合。`View` 在构建时把父级传来的设置应用到单个根元素。多个根或没有可配置根元素时，外层样式和事件需要一个共同的 `Div`。CSS 解析、布局计算、命中测试和绘制由 AwAUI 处理。 |
| 状态与调度 | [State.kt](../src/AwAUI.Kotlin/State.kt) 提供泛型工厂 `state(initial)` 和属性委托。与 KVUE 的 [ReadRef](https://github.com/IceCream-QAQ/KVUE/blob/26fab1d172d86559792050b07c1e6053c9cee75d/kvue-runtime/src/main/kotlin/com/IceCreamQAQ/KVUE/reactive/ReadRef.kt) 和 [RefValue](https://github.com/IceCream-QAQ/KVUE/blob/26fab1d172d86559792050b07c1e6053c9cee75d/kvue-runtime/src/main/kotlin/com/IceCreamQAQ/KVUE/reactive/RefValue.kt) 一样，委托直接访问底层状态。这里通过扩展函数读写原生 `State<T>.Value`，无需额外的包装对象。相等比较、依赖跟踪和请求帧由框架完成。条件分支读取状态会让组件重建，子节点的 `Text.Bind` 读取只更新绑定。 |
| 事件与可空类型 | 通过 Kotlin Lambda 直接传递 `Func<string?>`、`Action<PointerEvent>`、`Action<InputEvent>`。[Actions.kt](../src/AwAUI.Kotlin/Actions.kt) 用 `OnClick` 接收普通指针点击，`.onTapGesture` 保留按钮原有动作。`FrameRequested.subscribe` 返回可关闭的 CLR 事件订阅。`Id` 可为 null，`BindClass` 可以返回 null。原始指针事件的 C# `in` 形参使用 `kotlin.clr.byref`。 |
| 组件与列表 | [View](../src/AwAUI.Kotlin/Component.kt) 将 `Build` 转给 `body`。`KComponent<P>` 继承 `View`，只存储最新的 Props。`ForEach` 为每项写入 `Node.Key`，直接复用 DSL 已插入的根节点，或追加回调返回的组件。类型匹配、Key 查找、移动、挂载和移除都由 AwAUI 的 Fiber 与 Reconciler 处理。 |
| 导航与浮层 | [Navigation.kt](../src/AwAUI.Kotlin/Navigation.kt) 将环境与路由交给 `Context`、`RouteTable`、`NavigationHost` 和 `Navigator`。导航容器用单格 CSS Grid 把可用高度传给当前页。[Presentation.kt](../src/AwAUI.Kotlin/Presentation.kt) 在原生 `Portal` 中显示面板，在挂载期间管理焦点、滚动与指针锁。 |
| 手势与动画 | [Interaction.kt](../src/AwAUI.Kotlin/Interaction.kt) 在按下事件的捕获阶段为挂载元素注册原生识别器。[Animation.kt](../src/AwAUI.Kotlin/Animation.kt) 在 `BindVisual` 中修改 `VisualProps`，使用 `UIClock` 调度帧并用 `SpringSimulation` 计算弹簧进度。动画中断时从最近显示的值开始，卸载后待执行的回调会停止排帧。 |
| 绘图与互操作 | [Drawing.kt](../src/AwAUI.Kotlin/Drawing.kt) 封装 `DrawingSurface`、`GpuViewport` 和 `NativeViewHost`。核心库通过 AwAUI.UI 已有的传递依赖引用 Foundation、Graphics 和 Platform，桌面后端仍由宿主独立引用。 |
| 标准控件与表格 | [Controls](../src/AwAUI.Kotlin.Controls) 返回 AwAUI.Controls 的原生组件。控件的样式和事件由上游 Props 协议接收。虚拟列表与网格复用 `ItemsRepeater`，[表格](../src/AwAUI.Kotlin.DataGrid/Table.kt) 以 Kotlin 属性引用生成强类型读写委托，交给原生 DataGrid 排序、编辑和虚拟化。 |
| 主题与翻译 | [Themes](../src/AwAUI.Kotlin.Themes/Theme.kt) 按窗口安装 Fluent 样式并切换主题。 [Localization](../src/AwAUI.Kotlin.Localization/Translations.kt) 使用原生 `LocalizationManager`、`LocalizationProvider` 和 JSON、XML、PO 数据源。 |
| 宿主 | [Application.kt](../src/AwAUI.Kotlin.Hosting/Application.kt) 先注册桌面平台再选择渲染器。通过 `RunApplication` 和原生 `Window(options)` 保留尺寸限制。[Window.kt](../src/AwAUI.Kotlin.Hosting/Window.kt) 使用 `CreateHost` 离屏渲染。运行结束时恢复 `Reactive.CurrentThreadDispatcher` 并释放构建器。 |

[标记编译器的 CSharpEmitter](https://github.com/AwAUI/AwAUI/blob/f55664328f89284358560378fc9c0b763b7dd84c/src/Markup/AwAUI.Markup.Compiler/CodeGen/CSharpEmitter.cs#L417-L427) 输出 C# 类和 `protected override Node Build()`。参考的 [PureCSharpTodo](https://github.com/AwAUI/AwAUI/tree/f55664328f89284358560378fc9c0b763b7dd84c/samples/PureCSharpTodo) 关闭了标记编译器，仍引用 Props 生成器。本项目不引用二者。应用可以绕开标记编译器这一点已通过两个实际程序验证。

### 为什么必须处理 Props

[Component.cs](https://github.com/AwAUI/AwAUI/blob/f55664328f89284358560378fc9c0b763b7dd84c/src/AwAUI.UI/Components/Component.cs#L139-L173) 中 `PropsEqual` 默认返回 true，`AdoptProps` 默认为空，`CanAdoptProps` 默认返回 true。直接在无生成器的普通子组件构造器里存放外部参数，可能一直读到首帧的值。

1. [Reconciler](https://github.com/AwAUI/AwAUI/blob/f55664328f89284358560378fc9c0b763b7dd84c/src/AwAUI.UI/Reconciliation/Reconciler.cs#L146-L178) 先比较具体类型和 Key，再询问能否接收新参数。`KComponent` 使用可替换的 Props 容器，同类型实例可以接收新值。框架先做具体类型检查是内部泛型转换的前提。
2. [更新组件时](https://github.com/AwAUI/AwAUI/blob/f55664328f89284358560378fc9c0b763b7dd84c/src/AwAUI.UI/Reconciliation/Reconciler.cs#L463-L486)，参数不相等才调用 `AdoptProps` 并重建原实例。相等且自身无脏依赖时跳过。新建对象仅传递新参数，存活实例的局部状态保持不变。
3. 把所有影响输出和行为的字段放入不可变 Props 的主构造器，包括回调。`data class` 的相等比较只覆盖主构造器属性。原地修改共享对象、忽略回调的自定义 `equals` 或把初始参数永久捕获到字段中，都会破坏这一约定。
4. 自定义组件把外部链式设置保存在一个回调中。`PropsEqual` 同时比较该回调的引用，`AdoptProps` 在保留原实例的同时接收新设置。父级重新创建样式回调时，即便样式值相同，子组件也可能重新构建。
5. Todo 故意传入捕获当前完成状态的回调，连续点击可以暴露旧闭包。每次创建新 Lambda 也可能使其他行继续执行 `Build`。Key 保证的是匹配身份，不能保证每次重排都跳过构建。需要减少构建时可复用语义不变的回调。若业务要求重置组件状态，应更换 Key。

[State.cs](https://github.com/AwAUI/AwAUI/blob/f55664328f89284358560378fc9c0b763b7dd84c/src/AwAUI.UI/Reactive/State.cs)、[UIRoot.cs](https://github.com/AwAUI/AwAUI/blob/f55664328f89284358560378fc9c0b763b7dd84c/src/AwAUI.UI/UIRoot.cs) 和 [MVVM 与状态文档](https://github.com/AwAUI/AwAUI/blob/f55664328f89284358560378fc9c0b763b7dd84c/docs/mvvm-and-state.md) 解释了依赖追踪和更新调度。实验只使用原生响应式状态，没有引入 `AwAUI.Mvvm`。

## 自动化验证结果

在 macOS arm64 上执行 [scripts/verify.sh](../scripts/verify.sh)，锁定还原与构建成功，0 警告、0 错误，**42 组检查全部通过**。四个示例的首帧来自本次软件渲染。使用不同平台的系统字体时，字形和文本宽度可能不同。

Counter 使用 `var count by state(0)`。Todo 用同一套泛型委托处理布尔值、文本和任务列表。委托的读取位置决定更新范围。数字标签在 `Text.Bind` 内读取计数，增减和复位只更新文本。删除确认状态在 `TaskRow.body` 中决定分支，切换时由 AwAUI 协调该行的子节点。

| 层次 | 通过的检查 | 关键断言 |
| --- | --- | --- |
| 程序集 | [1. 核心边界](../tests/Architecture.kt) | `UiScope` 只有一个原生 `NodeList` 实例字段，`View` 直接继承 AwAUI `Component`，只声明一个用于配置根元素的回调字段，`KComponent` 继承 `View` 并只声明一个泛型实例字段。核对核心程序集引用白名单。 |
| UIRoot | [2. 原生节点、绑定](../tests/ComponentChecks.kt) | 原样插入传入对象，检查 `Fragment` 和子树类型。`BindClass` 从 null 变为 active，`BindStyle` 更新宽度，元素引用不变。 |
| UIRoot 与离屏绘制 | [3. 链式调用和列表](../tests/ViewChecks.kt) | 检查链式设置保留原生类型、引用、已有内联声明和类名。`ForEach` 的布局子树只插入一次，两个根节点的 Key 与顺序正确。按坐标点击布局和按钮，检查尺寸覆盖、点击回调与按钮原有动作。 |
| UIRoot | [4. 双向输入](../tests/ViewChecks.kt) | 普通和密码输入框共享委托属性。验证程序赋值、键入回写、文本镜像、密码标记、焦点与元素身份。 |
| UIRoot | [5. 自定义组件插入](../tests/CustomViewChecks.kt) | 直接构造、显式插入和 `ForEach` 每次只插入一次。嵌套作用域即使抛出异常也能恢复。多根组件可以统一设置内边距。 |
| UIRoot | [6. 自定义组件参数更新](../tests/CustomViewChecks.kt) | 依次替换外层样式与点击动作、替换 Props、移除外层设置，确认根元素、局部值与挂载次数保持不变。 |
| UIRoot | [7. 计算值与动态样式](../tests/CustomViewChecks.kt) | `computed` 驱动颜色、类名、透明度。动态声明前后穿插的静态样式仍然有效，父组件只构建一次。 |
| 离屏绘制 | [8. 布局和交互](../tests/CustomViewChecks.kt) | 核对网格列宽和堆叠子项的右下角坐标。多行输入后点击按钮的内容子节点，检查焦点变化、点击回调、卸载后引用清除。 |
| 离屏绘制 | [9. 自定义控件](../tests/CustomViewChecks.kt) | 包装输入框后内部与外部提交动作各触发一次，自定义按钮禁用状态生效。核对富文本、可选中文本内容及内联 SVG 的尺寸。 |
| UIRoot | [10. Props 与生命周期](../tests/ComponentChecks.kt) | 相同参数跳过重建。只换回调时原按钮触发新回调，记录从 a 变为 ab。再换标题，局部值仍为 42。挂载、副作用、依赖变化清理、卸载清理依次执行。移除后写局部状态和卸载后写父状态均不再请求帧。 |
| UIRoot | [11. Counter](../tests/Checks.kt) | 订阅和关闭 `FrameRequested`，检查 `NeedsFrame`。文本经过 0、4、5、4、0、−1、0，并验证负数切换文字颜色，始终是同一 `TextElement`，`Build` 只执行 1 次。卸载后写入 10 不排帧，旧标签保持 0。 |
| UIRoot | [12. Todo 小列表](../tests/TodoChecks.kt) | 展开删除确认并反转列表。首尾元素、对应 `Owner` 组件和确认按钮保持身份。连续完成、撤销、删除到空、忽略空输入、重新添加，检查条件节点、输入值与 `Computed` 统计。 |
| UIRoot | [13. Todo 12 个 Key](../tests/TodoChecks.kt) | 反转后逐一检查全部 12 个元素的引用，删除中间任务后验证摘离与相邻节点位置。覆盖当前版本中超过 8 个同级节点的哈希匹配路径。 |
| 离屏绘制 | [14. Todo 输入](../tests/TodoChecks.kt) | 在输入框中心投递指针事件，用 `HeadlessWindow.SendText` 输入，再点击添加。验证新标题、统计和已渲染的帧。 |
| UIRoot | [15. 回车提交](../tests/TodoChecks.kt) | 仅空格时禁用添加，输入标题后启用。回车后添加去掉两端空白的任务，清空输入并再次禁用按钮。 |
| 离屏绘制 | [16. Counter 命中与像素](../tests/Checks.kt) | 确认 `Software` 后端、380×320 帧缓冲与有效布局。按按钮中心坐标发送 Down/Up，读回数字 1、构建次数 1、变化的 RGBA 字节和恢复的线程调度器。 |
| Kotlin 委托 | [17. 状态与类型推导](../tests/Checks.kt) | `state(3)` 和 `state("before")` 分别推导整数和字符串。对同一个原生状态，`var` 写入能由 `Value` 读到，`Value` 写入能由 `val` 和 `var` 读到。同值写入不请求新帧。 |
| UIRoot | [18. 上下文与导航](../tests/NavigationChecks.kt) | 内层上下文优先。验证带整数参数的页面、返回值、替换、回到根页面和局部状态保留。 |
| 离屏交互 | [19. 手势与拖放](../tests/InteractionChecks.kt) | 投递按下、移动、抬起和拖放事件。检查双击、长按、平移、开始拖放和过滤载荷。 |
| 离屏交互 | [20. 滚动与形状](../tests/InteractionChecks.kt) | 核对圆形裁剪声明、滚动通知、直接跳转和跨帧定位。 |
| UIRoot | [21. 动画时间线](../tests/RenderingChecks.kt) | 可控时钟驱动线性与弹簧变换。检查中间帧、反向中断、终点和卸载后停止调度。 |
| 离屏绘图 | [22. 画布和外部视图](../tests/RenderingChecks.kt) | 读回画布和 `GpuSurface` 备用位图像素，核对 Headless 原生视图插槽的挂载、布局与释放。 |
| 离屏交互 | [23. 浮层](../tests/StudioChecks.kt) | 验证浮层位置、Esc 与点击背景关闭、Tab 焦点循环、警示框按钮、悬停提示和关闭后释放锁。 |
| 离屏交互 | [24. Orbit Studio](../tests/StudioChecks.kt) | 切换配色并读回画面，检查动画与导航、详情页高度、滚动和返回后元素身份。 |
| 应用宿主 | [25. 单窗口](../tests/ApplicationChecks.kt) | 验证标题、尺寸上下限、调整大小开关、字体配置入口、渲染器和退出后调度器。 |
| 应用宿主 | [26. 多窗口](../tests/ApplicationChecks.kt) | 同一 Headless 平台打开两扇窗口，核对数量与退出码。 |
| 语言资源 | [27. 资源与回退](../tests/LocalizationChecks.kt) | 在同一管理器中加载 JSON、XML、PO 和内存字典。验证子树读取、带参数翻译、缺失键回退、原地切换语言和英语单复数。 |
| 离屏交互 | [28. 控件和主题](../tests/CatalogChecks.kt) | 核对中性灰主题的浅色与深色侧栏像素。点击开关与复选框、按方向键调节滑块、在下拉浮层选色。核对语言切换保留状态，浅色、深色、跟随系统、高对比度和紧凑模式可从界面选择。 |
| 离屏交互 | [29. 选择与导航](../tests/CatalogChecks.kt) | 检查单选、列表、菜单、折叠面板、标签页、树节点与侧栏开关。 |
| 数据展示 | [30. 列表与网格](../tests/CatalogChecks.kt) | 一万项记录中，确认首次仅挂载视口和预取范围内的项，切换灰阶和彩色时色号随之更新，切换网格列数后格宽变化，滚到末尾时可访问第 10,000 项。 |
| 数据展示 | [31. 表格](../tests/CatalogChecks.kt) | 点击编号表头两次切换至降序，选中第一行后按回车编辑名称，提交后检查详情中的新值和关闭后保留的排序。 |
| 图标 | [32. 图形与语义](../tests/StyleAndIconChecks.kt) | 逐项解析 1,878 个图形，检查别名和原生缓存、装饰与图片角色、尺寸以及 currentColor 改变后的像素。 |
| 样式 | [33. Kotlin CSS DSL](../tests/StyleAndIconChecks.kt) | 核对规则组、媒体查询、单位和简写覆盖顺序。离屏投递指针移动，检查已有悬停回调仍执行，绑定宽度改变后元素身份不变。 |
| 路由 | [34. URL 导航](../tests/RouterChecks.kt) | 核对命名 URL、静态路径优先级、类型约束、查询、重定向、守卫、404、延迟页面、参数更新、结果回传、后退和公共布局复用。 |
| 路由 | [35. 独立分支](../tests/RouterChecks.kt) | 在两个有独立栈的分支之间来回切换，验证返回时原先的元素引用保持不变。 |
| 图鉴 | [36. 图标搜索与详情](../tests/StyleAndIconChecks.kt) | 真实文本输入筛选图标，点击图形打开路径详情，调整大小和反色，检查代码片段同步变化。返回后原网格、输入值和工具栏保持不变。 |
| 数据表格 | [37. 强类型列](../tests/CatalogChecks.kt) | 整数和布尔属性通过委托读写，保留 CLR 类型，属性名绑定为空。 |
| 文本 | [38. 编辑事件](../tests/EditingChecks.kt) | 输入框选区、复制剪切、拦截粘贴、组字中的回车和中文提交。 |
| 文本 | [39. 跨段选择](../tests/EditingChecks.kt) | 跨段选区几何、清除选区后保留高亮、零面积矩形锚点和 Esc 关闭。 |
| 图鉴 | [40. 文本编辑页](../tests/EditingChecks.kt) | 光标定位、选区浮层随文字更新、查找、组字、切换语言和重置。 |
| 图鉴 | [41. 子窗口](../tests/ApplicationChecks.kt) | 模拟桌面打开、重建和关闭预览窗，验证标题栏和关闭按钮命中区域。 |
| CLR 启动 | [42. 注册前后对照](../tests/Checks.kt) | 新进程在注册前无法创建桌面平台，注册后得到当前系统的后端。macOS 为 `macOS / AwAUI.MacOS`，初版 Linux 验证为 `Linux / AwAUI.X11`。 |

第 1、2 组保护可观察的结构边界。结合 [DSL 全部实现](../src/AwAUI.Kotlin) 的源码检查，作用域没有跨帧缓存、旧树、观察者表或更新队列。黑盒测试本身无法形式化证明任意实现内部绝无重复算法。`tests` 中用于按 id 查找元素的遍历只读取框架已挂载的树。

测试参照 AwAUI 的 [ElementBindingTests](https://github.com/AwAUI/AwAUI/blob/f55664328f89284358560378fc9c0b763b7dd84c/tests/AwAUI.UI.UnitTests/Reactive/ElementBindingTests.cs)、[ReconcilerTests](https://github.com/AwAUI/AwAUI/blob/f55664328f89284358560378fc9c0b763b7dd84c/tests/AwAUI.UI.UnitTests/ReconcilerTests.cs) 和 [PipelineFrameTests](https://github.com/AwAUI/AwAUI/blob/f55664328f89284358560378fc9c0b763b7dd84c/tests/AwAUI.UI.UnitTests/PipelineFrameTests.cs#L115-L144)。执行的是本仓库的 Kotlin 断言，未运行上游完整测试套件。

### 控件图鉴

[控件图鉴](catalog.png) 的默认窗口为 1100×748。在本机首帧上，10,000 条记录的列表挂载了 12 行，三列网格挂载了 18 张色卡，表格挂载了 12 行。测试用数量上限断言，允许窗口尺寸、预取策略和字体影响具体数量。虚拟化节省的是渲染节点。数据源仍然在内存中，构建原生集合时会复制记录引用。当前用普通 .NET 运行时验证强类型属性列，未验证裁剪和 NativeAOT。

使用临时 AppKit 测试程序启动控件图鉴，窗口报告 `GPU (Metal)`。在窗口内操作夜景开关、太阳高度、深色模式和语言按钮，再依次访问各分类。窗口标题也会随语言变化。主题、编辑、排序和虚拟化的具体断言见 [CatalogChecks.kt](../tests/CatalogChecks.kt)。

升级至 0.3.8 时，导航容器的单行 Grid 可能被内容撑开，使列表和表格分别挂载全部 10,000 行，星轨详情页无法滚动。导航与路由宿主改用 `minmax(0px,1fr)`，图鉴面板允许 `min-height:0`。图标页在本机首屏挂载 35 个图标，测试也会检查其挂载数量。

在 macOS 上以 Metal 启动图鉴，验证了光标与选区浮层、系统标题栏、扩展标题栏、无边框窗口和子窗口关闭。中文组字与剪贴板测试使用 Headless 输入客户端，不会操作系统剪贴板。

### 图标、样式与 URL 路由

[图标模块](../src/AwAUI.Kotlin.Icons) 以 Lucide 1.56.0 为准，包含 2,143 个文件名。按 SVG 绘制内容合并别名后有 1,878 个图形。14 组不同文件名生成同一个 Kotlin 属性名，生成器会核对它们是否确实指向同一图形。单独用 CLR 反射读回 2,129 个图标属性，得到 1,878 个不同的非空文档。图标包随附 `LICENSE-Lucide`。

[主题样式](../samples/catalog/Styles.kt) 以 Kotlin 类型化规则生成 CSS，沿用原生解析、布局、伪类和媒体查询。图鉴十个页面通过 [Router](../src/AwAUI.Kotlin.Router) 的同一布局壳渲染。页面工厂使用本次导航的 `RouteContext`。全局的 `useRoute()` 会跟随最前面的页面变化，后台条目不应拿它当自己的构造参数。

AwAUI.Router 的 `GoBranchAsync` 在切回已访问分支时重新访问分支栈顶地址。分支内默认允许复用，普通页面则默认在参数变化时创建新实例。原生 `Pop` 会把内存历史的最后一个地址替换成返回目标，可能形成两个相邻的相同 URL。封装的 `back()` 在没有可弹出的页面时跳过这些重复项。浏览器历史仍使用原生机制。本次验证使用内存历史，没有运行浏览器或文件路由生成器。

### 离屏图与原生窗口分开核验

[Counter](counter.png)、[Todo](todo.png) 和 [Orbit Studio](studio.png) 的首帧从 `HeadlessWindow.Framebuffer` 编码，尺寸分别为 380×320、620×420 和 860×560。裸 `UIRoot()` 测试不含像素渲染。离屏测试使用完整的 UIHost、默认文本引擎和软件渲染器。

在 macOS 原生窗口测试中，临时 AppKit 程序调用示例入口，在同一进程的 `NSWindow` 中投递鼠标和键盘事件，抓取窗口画面。两个窗口的缩放系数都是 2。Counter 完成自定义按钮增减、负数变红和复位，复位截图与初始截图一致。Todo 完成反转、键入、按钮添加、回车添加、勾选和窗口调整。初次模拟点击时有一轮输入尚未显示，添加按钮仍禁用。复测在输入后增加等待并核对按钮状态，确认两次提交分别添加了两条任务，按钮添加后焦点回到输入框。展开删除确认后反转列表，确认按钮跟随原任务移动。两个窗口通过 `performClose` 关闭，进程均返回 0。此项与下面的 X11 测试独立于默认验证脚本。

Orbit Studio 在本机的 AppKit 窗口分别使用软件渲染和 Metal，GPU 测试确认 `UIHost.BackendName` 为 `GPU (Metal)`。通过窗口事件切换配色、播放动画、进入详情、滚动和返回、打开对话框与底部面板、切换动画曲线、打开锚定浮层、确认复位并调整窗口大小。复位后窗口截图与启动时一致。外部 GPU 纹理导入及嵌入真实的第三方原生视图尚未实测，离屏插槽和备用位图测试只覆盖封装与资源生命周期。

初版另行运行 [scripts/x11-smoke.sh](../scripts/x11-smoke.sh)，在 Xvfb 虚拟显示器上启动两个真实的 X11 客户端进程。脚本等待窗口映射且出现文字像素，使用 XTEST 发送真实 X 事件，在远离按钮的区域比较点击前后读回的像素，再发送 `WM_DELETE_WINDOW` 并等待退出码 0。

```text
PASS X11 Counter 380x320, mapped, painted, clicked, repainted, closed
PASS X11 My tasks 620x420, mapped, painted, clicked, repainted, closed
```

这验证了 Linux X11 窗口、事件循环和软件呈现。没有连接物理显示器，未验证 Wayland、Windows、Linux GPU、AOT 或跨平台字体一致性。X11 窗口测试只断言局部像素改变，具体文本和对象身份由 Kotlin 测试核实。

### NuGet 跨程序集验证

按 [本地打包说明](guide.md#本地打包) 构建 9 个 Release 包，包括核心库、宿主以及 Controls、Themes、Localization、DataGrid、Icons、Style 和 Router。每个包使用 Apache-2.0 许可表达式，主程序集在 `lib/net10.0/` 下。上游库通过 NuGet 依赖引用。

早期验证在仓库外创建独立 DotKt 工程，指定独立的 `NUGET_PACKAGES` 和本机依赖回退源，只显式引用这 9 个本地开发包。直接编译[开发指南](guide.md)中的 `Counter` 和自定义 `CountLabel`，离屏依次点击加号和减号，文本为 `Count: 0`、`Count: 1`、`Count: 0`，元素引用保持不变。同一个独立工程还编译了星轨动效工作室和控件图鉴。星轨、控件图鉴首页和直达地址 `/icons/search` 的三张软件渲染首帧分别与仓库 Debug 工程的输出逐字节一致。

## 互操作问题和最小复现

### 1. NuGet 注入的桌面启动钩子没有执行

用以下命令可以同时检查两类 MSBuild 源文件项和运行时表现。

```bash
dotnet msbuild samples/Samples.csproj -getItem:Compile,KotlinCompile
dotnet run --project tests --no-build
```

本次 `Compile` 包含三个 `AwAUI.Desktop.*.Bootstrap.cs`，初版 `KotlinCompile` 只包含当时示例的四个 Kotlin 文件。[Linux 包的 targets](https://github.com/AwAUI/AwAUI/blob/f55664328f89284358560378fc9c0b763b7dd84c/src/AwAUI.Desktop.Linux/buildTransitive/AwAUI.Desktop.Linux.targets) 注入了带 `ModuleInitializer` 的 C# 文件。DotKt 的 [Language.targets](https://github.com/tmyt/dotkt/blob/6ed5f06aca8823d487132f63b6a65fe3133c94f0/packaging/DotKt.Toolchain/buildShared/DotKt.Language.targets) 覆盖了 `CoreCompile`，实际编译输入由 `KotlinCompile` 提供。因此 NuGet 的 MSBuild 注入已经发生，源文件里的初始化逻辑没有编进 Kotlin 应用。

最小对照是在引用 `AwAUI.Desktop.Linux` 的全新 DotKt 进程中执行以下语句。[实际检查](../tests/Checks.kt) 还会检查异常类型与注册后的目标 OS。

```kotlin
println(AwAUI.Desktop.DesktopPlatform.TargetOS)
try {
    AwAUI.Desktop.DesktopPlatform.Create()
} catch (e: System.PlatformNotSupportedException) {
    println(e.Message)
}
AwAUI.Desktop.Linux.LinuxDesktopBackend.Register()
println(AwAUI.Desktop.DesktopPlatform.TargetOS)
```

测试日志原文如下。

```text
Before Register: unsupported / (none)
Expected PlatformNotSupportedException: AwAUI.Desktop 没有为目标平台引用窗口后端。请通过 NuGet PackageReference 引用 AwAUI.Desktop.Windows / AwAUI.Desktop.macOS / AwAUI.Desktop.Linux，或在项目中显式调用 UsePlatform(...) 传入自定义 PlatformBackend。
After Register: Linux / AwAUI.X11
```

宿主在平台自动检测之前直接调用 [LinuxDesktopBackend.Register](https://github.com/AwAUI/AwAUI/blob/f55664328f89284358560378fc9c0b763b7dd84c/src/AwAUI.Desktop.Linux/LinuxDesktopBackend.cs)、[WindowsDesktopBackend.Register](https://github.com/AwAUI/AwAUI/blob/f55664328f89284358560378fc9c0b763b7dd84c/src/AwAUI.Desktop.Windows/WindowsDesktopBackend.cs) 和 [MacOSDesktopBackend.Register](https://github.com/AwAUI/AwAUI/blob/f55664328f89284358560378fc9c0b763b7dd84c/src/AwAUI.Desktop.macOS/MacOSDesktopBackend.cs)。三个入口都有 OS 判断。宿主为简化原型携带三个平台包，核心库不引用任何桌面包。初版在 Linux 上确认 Windows 和 macOS 入口不会覆盖 Linux 注册。重构后在 macOS 上也确认了本机后端注册和窗口行为。Headless 显式传入平台对象，完全不需要这些注册。该结果不能外推为 CLR 不执行已编译程序集里的模块初始化器。

### 2. 泛型 class 字面量与物理 CLR 基类不同

初版架构测试使用以下断言。

```kotlin
val component = KComponent::class as System.Type
check(component.BaseType == (AwAUI.UI.Component::class as System.Type))
```

下列探针输出省略了机器上的路径前缀。

```text
Unhandled exception. System.InvalidOperationException: Check failed
   at checks.ArchitectureKt.thinAdapter() in tests/Architecture.kt:line 18
```

```text
KComponent literal=awaui.kotlin.KComponent$star, interface=True, CLR base=awaui.kotlin.KComponent`2
```

DotKt 生成了星投影接口和带额外存储类型参数的 CLR 类。参见 [DotKt 关于泛型 classifier 的说明](https://github.com/tmyt/dotkt/blob/6ed5f06aca8823d487132f63b6a65fe3133c94f0/docs/dotkt-semantics.md#L1531-L1536)。测试改用 `(TaskRow::class as Type).BaseType!!.GetGenericTypeDefinition()` 获取真实基类，再检查其继承链与实例字段，避免硬编码编译器生成名称。这个差异只影响反射检查，正常的 Kotlin 继承、Props 传递和虚方法分派均已通过。

### 3. 同一个项目的两个构建进程共享中间文件

在 `dotnet build samples --no-restore -v:q` 尚未结束时启动 `dotnet run --project tests --no-restore`，会再次构建 Samples。一次并发尝试中第一个构建失败，输出只有 MSBuild 摘要。以下日志省略了本机目录前缀。

```text
dotkt.toolchain/0.9.37/build/DotKt.Toolchain.targets(358,5): error MSB3073: The command "dotnet "dotkt.toolchain/0.9.37/tools/bir2cir/bir2cir.dll" @"obj/Debug/net10.0/dotkt-bir2cir.rsp"" exited with code 1. [samples/Samples.csproj]
```

普通并发尝试并非每次失败。另写了 [scripts/repro-overlap.sh](../scripts/repro-overlap.sh)，可在 Linux 上用 `bash scripts/repro-overlap.sh` 单独复现。只需 DotKt、空的临时工程与一行 `fun main() = println("ok")`，无 AwAUI 引用。脚本先正常构建一次，再让第二次重编在前一个进程开始将 BIR 转换为 CIR 时启动，延迟第二个 Java 前端 15 秒来放大时间窗口。没有手工删改编译器中间文件。本次第一个进程退出码为 1，第二个退出码为 0。第一个进程报错如下。

```text
bir2cir: Could not find file 'obj/Debug/net10.0/bir/Main.bir.json'.
dotkt.toolchain/0.9.37/build/DotKt.Toolchain.targets(358,5): error MSB3073: The command "dotnet "dotkt.toolchain/0.9.37/tools/bir2cir/bir2cir.dll" @"obj/Debug/net10.0/dotkt-bir2cir.rsp"" exited with code 1. [overlap.csproj]
```

[DotKt.Toolchain.targets](https://github.com/tmyt/dotkt/blob/6ed5f06aca8823d487132f63b6a65fe3133c94f0/packaging/DotKt.Toolchain/build/DotKt.Toolchain.targets#L248-L258) 在重新编译时清理该工程的 BIR 目录。[bir2cir](https://github.com/tmyt/dotkt/blob/6ed5f06aca8823d487132f63b6a65fe3133c94f0/toolchain/bir2cir/Program.cs#L336-L376) 建立引用索引后再读取输入。受控复现确认这种竞争会导致相同错误码。第一次日志没有内层异常，无法证明它的根因完全相同。

验证脚本统一构建解决方案一次，之后都使用 `--no-build`。解决方案内部不同工程可以正常并行。诊断脚本专门触发故障，不参与正常测试。
