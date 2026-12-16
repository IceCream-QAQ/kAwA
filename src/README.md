# kAwA

Build native AwAUI nodes in Kotlin on .NET 10 with DotKt. The `kAwA` package supplies the DSL and property delegates. Add `kAwA.Hosting` for desktop windows and headless software rendering.

```kotlin
import AwAUI.UI.Component
import AwAUI.UI.Node
import awaui.kotlin.*

class Counter : Component() {
    private var count by state(0)

    override fun Build(): Node = ui {
        column {
            text { "Count: $count" }
            button("+") { count++ }
        }
    }
}
```

The delegate uses AwAUI's `State<T>`. The text lambda runs inside `Text.Bind`, so a click can update the existing label without rebuilding the component.

See [kAwA on GitHub](https://github.com/IceCream-QAQ/kAwA) for setup, examples and test commands. Licensed under Apache-2.0.
