# kAwA

kAwA is a SwiftUI-inspired Kotlin DSL for desktop apps on .NET 10. [DotKt](https://github.com/tmyt/dotkt) compiles the Kotlin sources into .NET assemblies. [AwAUI](https://github.com/AwAUI/AwAUI) manages the native UI tree, layout, input and rendering.

Custom views compose alongside built-in controls and share the same styling and event APIs. Reactive bindings update the affected text and styles in place. The desktop host supports multiple windows, GPU and software rendering, and headless tests.

## Packages

The SDK and runtime (`DotKt.Stdlib`) come from the [DotKt feed](https://dotkt.utatane.dev/nuget/index.json). The project's [NuGet.Config](https://github.com/IceCream-QAQ/kAwA/blob/master/NuGet.Config) maps `DotKt.*` to that feed.

| NuGet package ID | Kotlin import | Features |
| --- | --- | --- |
| evil-kt.kAwA | `awaui.kotlin.*` | Views, state, layout, gestures, text selection, highlights, IME events, navigation, overlays, drawing and animation |
| evil-kt.kAwA.Hosting | `awaui.kotlin.hosting.*` | Desktop windows, title bars, backdrops, owned windows and headless rendering |
| evil-kt.kAwA.Icons | `awaui.kotlin.icons.*` | Lucide 1.56.0, named lookup, typed icons and lazy SVG rendering |
| evil-kt.kAwA.Style | `awaui.kotlin.style.*` | Typed inline CSS, reactive declarations, selectors, variables and media rules |
| evil-kt.kAwA.Router | `awaui.kotlin.router.*` | URL routing, parameters, nested layouts, guards and stateful branches |
| evil-kt.kAwA.Controls | `awaui.kotlin.controls.*` | Forms, anchored popups, selection, tabs, tree views, split views, virtual lists and grids |
| evil-kt.kAwA.Themes | `awaui.kotlin.themes.*` | Per-window Fluent light, dark, system and high-contrast modes, compact density and custom colors |
| evil-kt.kAwA.Localization | `awaui.kotlin.localization.*` | Reactive translations, locale fallback, ICU plural rules and JSON, XML and PO resources |
| evil-kt.kAwA.DataGrid | `awaui.kotlin.datagrid.*` | Delegate-backed columns, editing, sorting, selection and row virtualization |

The Icons package includes the Lucide and Feather notices in `LICENSE-Lucide`.

[Project and screenshots](https://github.com/IceCream-QAQ/kAwA) · [Samples](https://github.com/IceCream-QAQ/kAwA/tree/master/samples) · [Apache 2.0](https://github.com/IceCream-QAQ/kAwA/blob/master/LICENSE)
