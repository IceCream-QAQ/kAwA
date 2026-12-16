# kAwA

用 Kotlin 写 [AwAUI](https://github.com/AwAUI/AwAUI) 界面，通过 [DotKt](https://github.com/tmyt/dotkt) 编译成 .NET 程序集。

`kAwA` 是一个实验性的声明式 UI DSL。`ui` 直接构造 AwAUI 的 `Node`，`state` 返回原生 `State<T>`。组件生命周期、依赖追踪、列表协调、布局和绘制都交给 AwAUI。库、示例和测试均用 Kotlin 编写，无需 C# 桥接代码或 `.awaui` 文件。

```kotlin
import AwAUI.UI.Component
import AwAUI.UI.Node
import awaui.kotlin.*

class Counter : Component() {
    private var count by state(0)

    override fun Build(): Node = ui {
        column {
            text { "Count: $count" }
            row {
                button("−") { count-- }
                spacer()
                button("+") { count++ }
            }
        }
    }
}
```

`count` 从初值推导为 `Int`。`text { ... }` 在 `Text.Bind` 内读取状态，点击按钮会更新现有的文本元素。这个例子里 `Build()` 只执行一次。若要根据状态增删节点，可以直接在 `Build()` 中使用 Kotlin 的 `if`。

| [Counter](samples/Counter.kt) | [Todo List](samples/Todo.kt) |
| --- | --- |
| ![Counter 的软件渲染首帧](docs/counter.png) | ![Todo List 的软件渲染首帧](docs/todo.png) |

## 快速开始

需要 Java 21+、.NET 10 SDK 和系统字体。仓库的 [global.json](global.json) 选择 SDK 10.0.405，允许同一功能带的更新补丁。项目使用 DotKt.Sdk 0.9.37、AwAUI 0.2.19，目标为 `net10.0`。构建时用 Java 运行 Kotlin 前端，生成的应用运行时使用 .NET。

```bash
git clone https://github.com/IceCream-QAQ/kAwA.git
cd kAwA
./scripts/verify.sh
```

脚本会按锁文件还原依赖，构建 [解决方案](kAwA.slnx)，运行 10 组检查，并将两个示例的首帧写到 `artifacts/counter.png` 和 `artifacts/todo.png`。默认使用 AwAUI Headless 和软件渲染，无需桌面或 Xvfb。Linux 上推荐安装 `fonts-dejavu-core`。

也可以在仓库根目录逐步执行。测试是一个使用 Kotlin `check` 的可执行程序，断言失败时返回非零退出码。

```sh
dotnet restore --locked-mode
dotnet build --no-restore
dotnet run --project tests --no-build
dotnet run --project samples --no-build -- counter counter.png
dotnet run --project samples --no-build -- todo todo.png
```

首次还原需要访问 [DotKt 包源](https://dotkt.utatane.dev/nuget/index.json) 和 [nuget.org](https://api.nuget.org/v3/index.json)。包源映射见 [NuGet.Config](NuGet.Config)。每个项目都有 `packages.lock.json`，无需单独编译上游框架。

## 打开交互窗口

在有桌面会话的环境中完成 Debug 构建后运行以下任一命令。

```sh
dotnet run --project samples --no-build -- counter --window
dotnet run --project samples --no-build -- todo --window
```

- **Counter** 支持增减和复位。可在 [绑定测试](tests/Checks.kt) 中查看组件构建次数和元素身份断言。
- **Todo List** 支持添加、完成、撤销和删除。点击一项的 **Remove**，再点击 **Reverse order**，可以看到删除确认按钮随原任务一起移动。这是稳定 Key 保留组件局部状态的例子。

[宿主](src/AwAUI.Kotlin.Hosting/Window.kt) 显式注册平台后端，再通过 `UsePlatformDetect()` 启动软件渲染窗口。Linux 可用 `AWAUI_LINUX_BACKEND=x11` 或 `wayland` 选择后端。已验证 Linux X11，其他桌面后端尚未实测。

Linux 上可选运行 `./scripts/x11-smoke.sh`。需要 `xvfb`、`xauth` 以及可导入 `Xlib` 的 Python 3。测试在独立的 Xvfb 显示器中启动两个窗口，发送点击，检查像素变化，再请求关闭。

## 接入 DotKt 项目

| 模块 | Kotlin 包 | 用途 |
| --- | --- | --- |
| [kAwA](src/AwAUI.Kotlin/AwAUI.Kotlin.csproj) | `awaui.kotlin` | UI DSL、状态委托、`Modifier` 和 `KComponent<P>` |
| [kAwA.Hosting](src/AwAUI.Kotlin.Hosting/AwAUI.Kotlin.Hosting.csproj) | `awaui.kotlin.hosting` | 可选的 `window`、`headless` 和 `saveFrame` |

可参照 [Samples.csproj](samples/Samples.csproj) 使用 `ProjectReference`。构造节点只需核心库，启动窗口或保存首帧时再引用宿主。入口见 [Main.kt](samples/Main.kt)。

- **状态**　`var count by state(0)` 直接读写 `State<Int>.Value`。已有原生状态也可用 `var count by existingState`。导入 `awaui.kotlin.*` 即可使用委托运算符。
- **更新范围**　`text { "Count: $count" }` 在绑定中读取状态，`text("Count: $count")` 在组件构建时读取。后者会让组件订阅该状态。
- **列表**　`keyed(tasks, { it.id }) { ... }` 为每项返回的原生节点设置 Key。使用同级内唯一且稳定的标识。更新列表时替换集合，让 AwAUI 检测到值变化。
- **组件**　无参数的组件可继承 `Component`。需要外部参数的组件可继承 `KComponent<P>`，把数据和回调放进不可变的 Props，从存活实例的 `props` 读取最新值。参考 [TaskRow](samples/Todo.kt)。
- **原生扩展**　`Modifier` 接受 id、key、class 和内联 CSS。`node(...)` 可以插入任意 AwAUI 节点。

### 本地打包

完成还原后，在仓库根目录用 Bash 执行以下命令，生成核心库和宿主的开发版 NuGet 包。示例和测试不参与打包。

```bash
dotnet pack kAwA.slnx -c Release --no-restore -p:PackageOutputPath="$PWD/artifacts/packages"
```

在消费项目的 NuGet 配置中把 `artifacts/packages` 的绝对路径添加为本地源，并将 `kAwA` 和 `kAwA.Hosting` 映射到该源。在使用 `DotKt.Sdk` 的项目中添加以下引用。

```xml
<ItemGroup>
  <PackageReference Include="kAwA" Version="[0.1.0-dev]" />
  <PackageReference Include="kAwA.Hosting" Version="[0.1.0-dev]" />
</ItemGroup>
```

只用核心 DSL 时可以省略第二项。DotKt 会根据包内的 DLL 在消费端生成编译引用所需的 KLIB。

## 验证与许可

[技术验证报告](docs/verification.md) 记录了版本、组件复用机制、跨程序集调用、自动化测试、已知限制和最小复现。

kAwA 使用 [Apache License 2.0](LICENSE)。DotKt 与 AwAUI 由各自项目维护，遵循各自的许可证。
