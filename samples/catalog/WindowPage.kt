package samples.catalog

import AwAUI.Platform.WindowBackdrop
import AwAUI.Platform.WindowCapabilities
import AwAUI.Platform.WindowCornerPreference
import AwAUI.Platform.WindowDecorations
import AwAUI.Platform.WindowTheme
import AwAUI.UI.Window
import awaui.kotlin.*
import awaui.kotlin.controls.*
import awaui.kotlin.hosting.openWindow
import awaui.kotlin.icons.*
import awaui.kotlin.themes.*

private fun WindowCapabilities.supports(flag: WindowCapabilities) = (this and flag) == flag

private class Postcard(private val model: CatalogState, private val frame: WindowDecorations) : View() {
    override fun body() = ui {
        val m = model
        val theme = m.appearance
        effect(theme) { Root!!.theme(theme) }
        VStack(spacing = 12) {
            if (frame != WindowDecorations.System) {
                HStack(spacing = 8) {
                    if (frame == WindowDecorations.ExtendClientArea) {
                        val inset = Root?.Host?.Window?.TitleBarInsets?.Left ?: 0.0
                        if (inset > 0.0) VStack {}.width(inset.toInt())
                    }
                    Icon(Icons.Mountain).size(17)
                    Text(m.t("windowTitle")).bold()
                    Spacer()
                    Button(action = { Root?.Host?.TopLevel?.Close() }) { Icon(Icons.X).size(16) }
                        .classes("plain history").windowRegion(WindowRegion.close)
                        .accessibilityLabel(m.t("closeWindow")).id("postcard-close")
                }.windowRegion(WindowRegion.caption).height(36).id("postcard-caption")
            }
            LandscapePreview(m).id("postcard-art").cornerRadius(10).css("overflow:hidden")
            HStack {
                Text(m.t(if (frame == WindowDecorations.System) "osHint" else "titleHint")).classes("tiny")
                Spacer()
                Button(m.t("close")) { Root?.Host?.TopLevel?.Close() }
                    .classes("secondary").id("close-postcard")
            }
        }.fillWidth().fillHeight().padding(16).classes("postcard")
    }
}

internal class WindowPage(initial: CatalogState) : KComponent<CatalogState>(initial) {
    private var frame by state(WindowDecorations.System)
    private var resizable by state(true)
    private var pin by state(false)
    private var material by state(false)
    private var child by state<Window?>(null)

    override fun onDisappear() {
        child?.Close()
    }

    private fun openPreview(owner: Window) {
        child?.Close()
        val m = props
        val decoration = frame
        val preview = owner.openWindow(m.t("windowTitle")) {
            size(560, 372)
            minSize(430, 300)
            decorations = decoration
            resizable = this@WindowPage.resizable
            topmost = pin
            backdrop = if (material) WindowBackdrop.Auto else WindowBackdrop.None
            cornerPreference = WindowCornerPreference.Round
            windowTheme = when (m.appearance) {
                Theme.dark -> WindowTheme.Dark
                Theme.light -> WindowTheme.Light
                else -> WindowTheme.System
            }
            content { Postcard(m, decoration) }
        }
        child = preview
        preview.Closed.subscribe { if (child === it) child = null }
    }

    private fun UiScope.capability(label: String, supported: Boolean) {
        VStack(spacing = 10) {
            Text(props.t(label)).classes("tiny")
            HStack(spacing = 6) {
                Icon(if (supported) Icons.CircleCheck else Icons.Minus).size(16)
                Text(props.t(if (supported) "supported" else "unsupported")).bold()
            }
        }.expanded()
    }

    override fun body() = ui {
        val m = props
        val host = Root!!.Host
        val owner = host?.TopLevel
        val caps = host?.Window?.Capabilities ?: WindowCapabilities.None
        val multiple = caps.supports(WindowCapabilities.MultipleWindows)
        val extended = caps.supports(WindowCapabilities.ExtendedClientArea)
        val backdrop = caps.supports(WindowCapabilities.SystemBackdrop)
        val pinned = caps.supports(WindowCapabilities.Topmost)
        val isOpen = child != null
        VStack(spacing = 16) {
            HStack(spacing = 16) {
                VStack(spacing = 16) {
                    HStack(spacing = 8) {
                        Icon(Icons.AppWindow).size(18)
                        Text(m.t("windowPreview")).fontSize(17).bold()
                        Spacer()
                        Text(m.t(if (isOpen) "liveWindow" else "inApp")).classes("pill")
                    }
                    VStack {
                        if (frame != WindowDecorations.None) HStack(spacing = 5) {
                            repeat(3) { Circle().size(8).classes("trafficLight") }
                            Spacer()
                            Text(m.t("windowTitle")).fontSize(12).bold()
                            Spacer()
                            if (frame == WindowDecorations.ExtendClientArea) Icon(Icons.X).size(14) else VStack {}.width(14)
                        }.height(34).padding(horizontal = 12)
                            .classes(if (frame == WindowDecorations.System) "systemBar" else "customBar")
                        LandscapePreview(m)
                    }.classes("miniWindow").expanded()
                    HStack(spacing = 10) {
                        Button(action = { if (owner != null) openPreview(owner) }) {
                            HStack(spacing = 7) {
                                Icon(Icons.ExternalLink).size(15)
                                Text(m.t(if (isOpen) "updateWindow" else "openWindow"))
                            }
                        }.classes("solid").id("open-window").disabled { owner == null || !multiple }
                        if (isOpen) {
                            Button(m.t("closePreview")) { child?.Close() }.classes("secondary").id("close-window")
                        }
                    }
                }.classes("panel").expanded().fillHeight()
                VStack(spacing = 18) {
                    Text(m.t("windowSettings")).fontSize(17).bold()
                    VStack(spacing = 8) {
                        Text(m.t("titlebar")).bold()
                        Picker(m.t("titlebar"), ::frame) {
                            option(WindowDecorations.System, m.t("nativeTitle"))
                            if (extended) option(WindowDecorations.ExtendClientArea, m.t("extendedTitle"))
                            if (caps.supports(WindowCapabilities.CustomChrome)) option(WindowDecorations.None, m.t("frameless"))
                        }.fillWidth().id("frame-style")
                    }
                    VStack {}.classes("divider")
                    Toggle(m.t("canResize"), ::resizable).id("resize-window")
                    Toggle(m.t("alwaysOnTop"), ::pin, enabled = pinned).id("topmost-window")
                    Toggle(m.t("useBackdrop"), ::material, enabled = backdrop).id("backdrop-window")
                    Spacer()
                    Text(m.t(if (owner == null) "headless" else "nextWindow")).classes("tiny")
                }.width(298).classes("panel").fillHeight()
            }.expanded()
            VStack(spacing = 18) {
                Text(m.t("windowSupport")).fontSize(17).bold()
                HStack(spacing = 14) {
                    capability("multiWindow", multiple)
                    capability("extendedTitle", extended)
                    capability("alwaysOnTop", pinned)
                    capability("useBackdrop", backdrop)
                }.id("window-support")
            }.classes("panel")
        }.expanded()
    }
}
