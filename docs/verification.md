# kAwA 技术验证

## 结论

**在 Counter 和 Todo 覆盖的范围内，Kotlin 可以只负责声明语法、组件参数适配和应用入口。** 核心库、宿主、示例和测试均由 DotKt 从 Kotlin 构建。直接继承 `AwAUI.UI.Component` 能进入框架原有的协调、依赖追踪、生命周期和渲染路径。无需 C# shim、标记编译器、Kotlin 虚拟节点树、额外的 Diff、状态引擎或 Compose Runtime，也无需为了运行 UI 自建 MVVM。

“只封装语法”有两处容易遗漏的工作。第一，带参数的 Kotlin 组件要实现 AwAUI 通常交给生成器的 Props 协议。第二，DotKt 构建的桌面程序要主动执行平台注册。两处均能用 Kotlin 完成。应用仍需决定数据如何更新、哪些输入参与相等比较、哪些 Key 能代表稳定身份。MVVM 可作为业务层选项，实验没有评估大型应用的数据组织方式。

## 版本与证据

通过 NuGet 包的 `.nuspec` 提取源码提交，按对应提交查阅源码。kAwA 使用已发布的 DotKt 和 AwAUI 包，构建时不依赖上游源码或定制的编译器。版本可从 [global.json](../global.json)、[Directory.Build.props](../Directory.Build.props) 和各工程的 `packages.lock.json` 复核。

| 项目 | 本次使用 |
| --- | --- |
| DotKt.Sdk、DotKt.Toolchain、DotKt.Stdlib | 0.9.37，SDK 与工具链元数据标有 Kotlin 2.4.21，[6ed5f06](https://github.com/tmyt/dotkt/tree/6ed5f06aca8823d487132f63b6a65fe3133c94f0) |
| AwAUI.UI、Headless、Desktop 各平台及其 AwAUI 传递包 | 0.2.19，[f556643](https://github.com/AwAUI/AwAUI/tree/f55664328f89284358560378fc9c0b763b7dd84c) |
| 编译与运行环境 | Debian 13 x86-64，OpenJDK JRE 21.0.13，无 `javac`，.NET SDK 10.0.405，Runtime 10.0.16，目标 `net10.0`。示例与测试用 Debug，独立 NuGet 消费工程用 Release |
| 平台及渲染 | AwAUI Headless 和 Linux X11，均使用软件渲染器和默认文本引擎。X11 在独立 Xvfb 上运行 |

DotKt [安装说明](https://github.com/tmyt/dotkt/blob/6ed5f06aca8823d487132f63b6a65fe3133c94f0/docs/user/getting-started.md)、[互操作说明](https://github.com/tmyt/dotkt/blob/6ed5f06aca8823d487132f63b6a65fe3133c94f0/docs/user/using-dotnet-from-kotlin.md) 和 [支持清单](https://github.com/tmyt/dotkt/blob/6ed5f06aca8823d487132f63b6a65fe3133c94f0/docs/user/supported-features.md) 是选型依据。构建机需要 Java 21+ 运行 Kotlin 前端，工具链要求 .NET 10.0.12 或更高的 10.0 补丁版本。使用 JRE 即可。这里没有验证 `net11.0`。

## Kotlin 与 AwAUI 的边界

| 功能 | 复用和封装方式 |
| --- | --- |
| UI 描述 | [Dsl.kt](../src/AwAUI.Kotlin/Dsl.kt) 的 `ui` 直接返回原生 `Fragment(NodeList)`，每一层作用域向原生列表追加节点。`Node` 是封闭基类，实际实例化 `Div`、`Text`、`Button`、`Input` 等具体子类。`node` 保留传入的对象引用。 |
| 布局与样式 | `row`、`column` 和 `spacer` 用 Flex CSS 描述 `Div`。[Modifier.kt](../src/AwAUI.Kotlin/Modifier.kt) 写入原生 `Id`、`Key`、`ClassValue` 和 `StyleValue`。CSS 解析、布局计算、命中测试和绘制都由 AwAUI 处理。 |
| 状态与调度 | [State.kt](../src/AwAUI.Kotlin/State.kt) 提供泛型工厂 `state(initial)` 和属性委托。与 KVUE 的 [ReadRef](https://github.com/IceCream-QAQ/KVUE/blob/26fab1d172d86559792050b07c1e6053c9cee75d/kvue-runtime/src/main/kotlin/com/IceCreamQAQ/KVUE/reactive/ReadRef.kt) 和 [RefValue](https://github.com/IceCream-QAQ/KVUE/blob/26fab1d172d86559792050b07c1e6053c9cee75d/kvue-runtime/src/main/kotlin/com/IceCreamQAQ/KVUE/reactive/RefValue.kt) 一样，委托直接访问底层状态。这里通过扩展函数读写原生 `State<T>.Value`，无需额外的包装对象。相等比较、依赖跟踪和请求帧由框架完成。条件分支读取状态会让组件重建，子节点的 `Text.Bind` 读取只更新绑定。 |
| 事件与可空类型 | 通过 Kotlin Lambda 直接传递 `Func<string?>`、`Action<PointerEvent>`、`Action<InputEvent>`。`FrameRequested.subscribe` 返回可关闭的 CLR 事件订阅。`Id` 可为 null，`BindClass` 可以返回 null。原始指针事件的 C# `in` 形参使用 `kotlin.clr.byref`。 |
| 组件与列表 | [Component.kt](../src/AwAUI.Kotlin/Component.kt) 只保留当前 Props。`keyed` 顺序创建每项描述并写入 `Node.Key`。类型匹配、Key 查找、移动、挂载和移除都由 AwAUI 的 Fiber 与 Reconciler 处理。 |
| 宿主 | [Window.kt](../src/AwAUI.Kotlin.Hosting/Window.kt) 单独引用桌面和 Headless 包。桌面使用 `AwAppBuilder.Run(Node)`，离屏使用 `CreateHost(Node)`。离屏宿主结束时关闭窗口、释放资源并恢复 `Reactive.CurrentThreadDispatcher`。 |

[标记编译器的 CSharpEmitter](https://github.com/AwAUI/AwAUI/blob/f55664328f89284358560378fc9c0b763b7dd84c/src/Markup/AwAUI.Markup.Compiler/CodeGen/CSharpEmitter.cs#L417-L427) 输出 C# 类和 `protected override Node Build()`。参考的 [PureCSharpTodo](https://github.com/AwAUI/AwAUI/tree/f55664328f89284358560378fc9c0b763b7dd84c/samples/PureCSharpTodo) 关闭了标记编译器，仍引用 Props 生成器。本项目不引用二者。应用可以绕开标记编译器这一点已通过两个实际程序验证。

### 为什么必须处理 Props

[Component.cs](https://github.com/AwAUI/AwAUI/blob/f55664328f89284358560378fc9c0b763b7dd84c/src/AwAUI.UI/Components/Component.cs#L139-L173) 中 `PropsEqual` 默认返回 true，`AdoptProps` 默认为空，`CanAdoptProps` 默认返回 true。直接在无生成器的普通子组件构造器里存放外部参数，可能一直读到首帧的值。

1. [Reconciler](https://github.com/AwAUI/AwAUI/blob/f55664328f89284358560378fc9c0b763b7dd84c/src/AwAUI.UI/Reconciliation/Reconciler.cs#L146-L178) 先比较具体类型和 Key，再询问能否接收新参数。`KComponent` 使用可替换的 Props 容器，同类型实例可以接收新值。框架先做具体类型检查是内部泛型转换的前提。
2. [更新组件时](https://github.com/AwAUI/AwAUI/blob/f55664328f89284358560378fc9c0b763b7dd84c/src/AwAUI.UI/Reconciliation/Reconciler.cs#L463-L486)，参数不相等才调用 `AdoptProps` 并重建原实例。相等且自身无脏依赖时跳过。新建对象仅传递新参数，存活实例的局部状态保持不变。
3. 把所有影响输出和行为的字段放入不可变 Props 的主构造器，包括回调。`data class` 的相等比较只覆盖主构造器属性。原地修改共享对象、忽略回调的自定义 `equals` 或把初始参数永久捕获到字段中，都会破坏这一约定。
4. Todo 故意传入捕获当前完成状态的回调，连续点击可以暴露旧闭包。每次创建新 Lambda 也可能使其他行继续执行 `Build`。Key 保证的是匹配身份，不能保证每次重排都跳过构建。需要减少构建时可复用语义不变的回调。若业务要求重置组件状态，应更换 Key。

[State.cs](https://github.com/AwAUI/AwAUI/blob/f55664328f89284358560378fc9c0b763b7dd84c/src/AwAUI.UI/Reactive/State.cs)、[UIRoot.cs](https://github.com/AwAUI/AwAUI/blob/f55664328f89284358560378fc9c0b763b7dd84c/src/AwAUI.UI/UIRoot.cs) 和 [MVVM 与状态文档](https://github.com/AwAUI/AwAUI/blob/f55664328f89284358560378fc9c0b763b7dd84c/docs/mvvm-and-state.md) 解释了依赖追踪和更新调度。实验只使用原生响应式状态，没有引入 `AwAUI.Mvvm`。

## 自动化验证结果

在无 `bin`、`obj` 的源码目录中清除 `DISPLAY` 和 `WAYLAND_DISPLAY`，执行 [scripts/verify.sh](../scripts/verify.sh)。锁定还原与构建成功，0 警告、0 错误，**10 组检查全部通过**。两个示例由软件渲染器绘制，输出与 `docs/` 内对应的首帧 PNG 逐字节一致。

Counter 使用 `var count by state(0)`。Todo 用同一套泛型委托处理布尔值、文本和任务列表。委托的读取位置决定更新范围。数字标签在 `Text.Bind` 内读取计数，增减和复位只更新文本。删除确认状态在 `TaskRow.Build` 中决定分支，切换时由 AwAUI 协调该行的子节点。

| 层次 | 通过的检查 | 关键断言 |
| --- | --- | --- |
| 程序集 | [1. 核心边界](../tests/Architecture.kt) | `UiScope` 只有一个原生 `NodeList` 实例字段，`KComponent` 直接继承 AwAUI `Component`，只声明一个泛型实例字段。核对核心程序集引用白名单。 |
| UIRoot | [2. 原生节点、绑定](../tests/ComponentChecks.kt) | 原样插入传入对象，检查 `Fragment` 和子树类型。`BindClass` 从 null 变为 active，`BindStyle` 更新宽度，元素引用不变。 |
| UIRoot | [3. Props 与生命周期](../tests/ComponentChecks.kt) | 相同参数跳过重建。只换回调时原按钮触发新回调，记录从 a 变为 ab。再换标题，局部值仍为 42。挂载、副作用、依赖变化清理、卸载清理依次执行。移除后写局部状态和卸载后写父状态均不再请求帧。 |
| UIRoot | [4. Counter](../tests/Checks.kt) | 订阅和关闭 `FrameRequested`，检查 `NeedsFrame`。文本经过 0、4、5、4、0，始终是同一 `TextElement`，`Build` 只执行 1 次。卸载后写入 10 不排帧，旧标签保持 0。 |
| UIRoot | [5. Todo 小列表](../tests/TodoChecks.kt) | 展开删除确认并反转列表。首尾元素、对应 `Owner` 组件和确认按钮保持身份。连续完成、撤销、删除到空、忽略空输入、重新添加，检查条件节点、输入值与 `Computed` 统计。 |
| UIRoot | [6. Todo 12 个 Key](../tests/TodoChecks.kt) | 反转后逐一检查全部 12 个元素的引用，删除中间任务后验证摘离与相邻节点位置。覆盖当前版本中超过 8 个同级节点的哈希匹配路径。 |
| 离屏绘制 | [7. Todo 输入](../tests/TodoChecks.kt) | 在输入框中心投递指针事件，用 `HeadlessWindow.SendText` 输入，再点击添加。验证新标题、统计和已渲染的帧。 |
| 离屏绘制 | [8. Counter 命中与像素](../tests/Checks.kt) | 确认 `Software` 后端、380×320 帧缓冲与有效布局。按按钮中心坐标发送 Down/Up，读回数字 1、构建次数 1、变化的 RGBA 字节和恢复的线程调度器。 |
| Kotlin 委托 | [9. 状态与类型推导](../tests/Checks.kt) | `state(3)` 和 `state("before")` 分别推导整数和字符串。对同一个原生状态，`var` 写入能由 `Value` 读到，`Value` 写入能由 `val` 和 `var` 读到。同值写入不请求新帧。 |
| CLR 启动 | [10. 注册前后对照](../tests/Checks.kt) | 新进程在注册前确实无法创建桌面平台，注册后三个平台入口在 Linux 上共同调用的最终结果为 `Linux / AwAUI.X11`。 |

第 1、2 组保护可观察的结构边界。结合 [DSL 全部实现](../src/AwAUI.Kotlin) 的源码检查，作用域没有跨帧缓存、旧树、观察者表或更新队列。黑盒测试本身无法形式化证明任意实现内部绝无重复算法。`tests` 中用于按 id 查找元素的遍历只读取框架已挂载的树。

测试参照 AwAUI 的 [ElementBindingTests](https://github.com/AwAUI/AwAUI/blob/f55664328f89284358560378fc9c0b763b7dd84c/tests/AwAUI.UI.UnitTests/Reactive/ElementBindingTests.cs)、[ReconcilerTests](https://github.com/AwAUI/AwAUI/blob/f55664328f89284358560378fc9c0b763b7dd84c/tests/AwAUI.UI.UnitTests/ReconcilerTests.cs) 和 [PipelineFrameTests](https://github.com/AwAUI/AwAUI/blob/f55664328f89284358560378fc9c0b763b7dd84c/tests/AwAUI.UI.UnitTests/PipelineFrameTests.cs#L115-L144)。执行的是本仓库的 Kotlin 断言，未运行上游完整测试套件。

### 离屏图与原生窗口分开核验

[Counter 首帧](counter.png) 和 [Todo 首帧](todo.png) 从 `HeadlessWindow.Framebuffer` 编码，尺寸分别为 380×320 和 620×420。裸 `UIRoot()` 测试不含像素渲染。离屏测试使用完整的 UIHost、默认文本引擎和软件渲染器。

另行运行 [scripts/x11-smoke.sh](../scripts/x11-smoke.sh)，在 Xvfb 虚拟显示器上启动两个真实的 X11 客户端进程。脚本等待窗口映射且出现文字像素，使用 XTEST 发送真实 X 事件，在远离按钮的区域比较点击前后读回的像素，再发送 `WM_DELETE_WINDOW` 并等待退出码 0。

```text
PASS X11 Counter 380x320, mapped, painted, clicked, repainted, closed
PASS X11 My tasks 620x420, mapped, painted, clicked, repainted, closed
```

这验证了 Linux X11 窗口、事件循环和软件呈现。没有连接物理显示器，没有验证 Wayland、Windows、macOS 原生窗口、GPU、AOT 或跨平台字体一致性。窗口测试只断言局部像素改变，具体文本和对象身份由 Kotlin 测试核实。

### NuGet 跨程序集验证

按 [本地打包说明](../README.md#本地打包) 构建 Release 包。两个包均使用 Apache-2.0 许可表达式，主程序集分别为 `lib/net10.0/AwAUI.Kotlin.dll` 和 `lib/net10.0/AwAUI.Kotlin.Hosting.dll`。它们只声明依赖，没有打入上游二进制文件或预生成的 KLIB。

在仓库外创建独立 DotKt 工程，指定全新的 `NUGET_PACKAGES`，只显式引用 `kAwA` 和 `kAwA.Hosting` 的本地开发包。直接编译 README 中的 Counter，在 `headless` 中先点击加号再点击减号。读到的文本依次是 `Count: 0`、`Count: 1`、`Count: 0`，元素引用保持不变，成功保存了 360×160 的 PNG。在消费端 `obj/Release/net10.0/klib/` 中确认 DotKt 为两个程序集分别生成了引用 KLIB。

## 互操作问题和最小复现

### 1. NuGet 注入的桌面启动钩子没有执行

用以下命令可以同时检查两类 MSBuild 源文件项和运行时表现。

```bash
dotnet msbuild samples/Samples.csproj -getItem:Compile,KotlinCompile
dotnet run --project tests --no-build
```

本次 `Compile` 包含三个 `AwAUI.Desktop.*.Bootstrap.cs`，`KotlinCompile` 只包含示例的四个 Kotlin 文件。[Linux 包的 targets](https://github.com/AwAUI/AwAUI/blob/f55664328f89284358560378fc9c0b763b7dd84c/src/AwAUI.Desktop.Linux/buildTransitive/AwAUI.Desktop.Linux.targets) 注入了带 `ModuleInitializer` 的 C# 文件。DotKt 的 [Language.targets](https://github.com/tmyt/dotkt/blob/6ed5f06aca8823d487132f63b6a65fe3133c94f0/packaging/DotKt.Toolchain/buildShared/DotKt.Language.targets) 覆盖了 `CoreCompile`，实际编译输入由 `KotlinCompile` 提供。因此 NuGet 的 MSBuild 注入已经发生，源文件里的初始化逻辑没有编进 Kotlin 应用。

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

宿主在 `UsePlatformDetect()` 之前直接调用 [LinuxDesktopBackend.Register](https://github.com/AwAUI/AwAUI/blob/f55664328f89284358560378fc9c0b763b7dd84c/src/AwAUI.Desktop.Linux/LinuxDesktopBackend.cs)、[WindowsDesktopBackend.Register](https://github.com/AwAUI/AwAUI/blob/f55664328f89284358560378fc9c0b763b7dd84c/src/AwAUI.Desktop.Windows/WindowsDesktopBackend.cs) 和 [MacOSDesktopBackend.Register](https://github.com/AwAUI/AwAUI/blob/f55664328f89284358560378fc9c0b763b7dd84c/src/AwAUI.Desktop.macOS/MacOSDesktopBackend.cs)。三个入口都有 OS 判断。宿主为简化原型携带三个平台包，核心库不引用任何桌面包。这里只验证了 Windows 与 macOS 入口可以编译，且它们在 Linux 进程中不会覆盖 Linux 注册。Headless 显式传入平台对象，完全不需要这些注册。该结果不能外推为 CLR 不执行已编译程序集里的模块初始化器。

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

DotKt 生成了星投影接口和带额外存储类型参数的 CLR 类。参见 [DotKt 关于泛型 classifier 的说明](https://github.com/tmyt/dotkt/blob/6ed5f06aca8823d487132f63b6a65fe3133c94f0/docs/dotkt-semantics.md#L1531-L1536)。测试改用 `(TaskRow::class as Type).BaseType!!.GetGenericTypeDefinition()` 获取真实基类，再检查其父类与实例字段，避免硬编码编译器生成名称。这个差异只影响反射检查，正常的 Kotlin 继承、Props 传递和虚方法分派均已通过。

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
