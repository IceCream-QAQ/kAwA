package samples.catalog

import awaui.kotlin.*
import awaui.kotlin.controls.*
import awaui.kotlin.localization.*
import awaui.kotlin.themes.*

internal class ChoicesPage(initial: CatalogState) : KComponent<CatalogState>(initial) {
    override fun body() = ui {
        val m = props
        HStack(spacing = 18) {
            VStack(spacing = 20) {
                Section(m.t("mode")) {
                    HStack(spacing = 24) {
                        RadioButton(m.t("walk"), m::mode, 0).id("walk")
                        RadioButton(m.t("bike"), m::mode, 1).id("bike")
                    }
                }
                VStack {}.classes("divider")
                Section(m.t("route")) {
                    List(listOf("trail0", "trail1", "trail2"), m::trail) { key ->
                        Text(m.t(key)).padding(7)
                    }.height(160).id("routes")
                }
                DisclosureGroup(m.t("tips"), m::expanded) {
                    Text(m.t("notes")).padding(10)
                }.id("tips")
            }.classes("panel").expanded().fillHeight()
            VStack(spacing = 18) {
                HStack {
                    Text(m.t("people")).bold()
                    Spacer()
                    Menu(m.t("menu")) {
                        item(m.t("solo")) { m.people = 1 }
                        item(m.t("group")) { m.people = 4 }
                    }.id("shortcuts")
                }
                HStack(spacing = 16) {
                    RepeatButton("−") { if (m.people > 1) m.people-- }.id("less").width(50)
                    Spacer()
                    Text { m.people.toString() }.fontSize(32).bold().id("people")
                    Spacer()
                    RepeatButton("+") { if (m.people < 12) m.people++ }.id("more").width(50)
                }
                Text(m.t("hold")).classes("tiny")
                Text(m.t("capacity")).bold()
                ProgressView(m.people.toDouble(), 12.0).fillWidth().id("capacity")
                VStack {}.classes("divider")
                Text(m.t("plan")).bold()
                Text { m.t("trail${m.trail}") + " · " + m.t(if (m.mode == 0) "walk" else "bike") }
                    .id("summary").classes("subtle")
            }.classes("panel").expanded().fillHeight()
        }.expanded()
    }
}

internal class NavigationPage(initial: CatalogState) : KComponent<CatalogState>(initial) {
    override fun body() = ui {
        val m = props
        VStack(spacing = 18) {
            HStack {
                Text(m.t("layout")).fontSize(18).bold()
                Spacer()
                Toggle(m.t("sidebar"), m::sidebar).id("sidebar")
            }
            NavigationSplitView(m::sidebar, width = 215, sidebar = {
                VStack(spacing = 12) {
                    Text(m.t("places")).bold().padding(8)
                    TreeView(m::location) {
                        item("mountain", m.t("mountain")) {
                            item("forest", m.t("forest"))
                            item("river", m.t("river"))
                        }
                        item("coast", m.t("coast")) {
                            item("island", m.t("island"))
                            item("ocean", m.t("ocean"))
                        }
                    }.id("tree").height(250)
                }.padding(10)
            }) {
                TabView(m::tab) {
                    tab(m.t("info"), "info") {
                        VStack(spacing = 15) {
                            val selected = m.location ?: "mountain"
                            val tone = landscapes.indexOf(when (selected) {
                                "forest" -> "forest"
                                "coast", "ocean", "island" -> "ocean"
                                else -> "mist"
                            })
                            Text(m.t(selected)).fontSize(21).bold().id("place")
                            Canvas(tone) { valley(tone, 85, false, true) }.fillWidth().height(195).cornerRadius(12)
                        }.padding(16)
                    }
                    tab(m.t("details"), "details") {
                        VStack(spacing = 16) {
                            Text(m.t("selection")).classes("subtle")
                            Text(m.t(m.location ?: "mountain")).fontSize(28).bold().id("place-detail")
                            Text(m.t("choose")).classes("tiny")
                        }.padding(20)
                    }
                }.id("tabs").fillWidth()
            }.id("split").expanded()
        }.classes("panel").expanded()
    }
}

internal class PreferencesPage(initial: CatalogState) : KComponent<CatalogState>(initial) {
    override fun body() = ui {
        val m = props
        VStack(spacing = 22) {
            Text(m.t("theme")).fontSize(18).bold()
            HStack(spacing = 14) {
                for (mode in listOf(Theme.system, Theme.light, Theme.dark, Theme.highContrast)) {
                    Button(m.t(if (mode == Theme.highContrast) "contrast" else mode.name)) {
                        m.appearance = mode
                        Root!!.theme(mode)
                    }.classes { if (mode == m.appearance) "solid" else "secondary" }
                        .id("appearance-${mode.name}").expanded()
                }
            }
            Toggle(m.t("compact"), m::compact).id("compact")
            effect(m.compact) { Root!!.compact(m.compact) }
            VStack {}.classes("divider")
            HStack(spacing = 8) {
                Text(m.t("locale")).fontSize(18).bold()
                Spacer()
                Button("简体中文") { m.strings.locale("zh-CN") }.classes("secondary").id("zh")
                Button("English") { m.strings.locale("en-US") }.classes("secondary").id("en")
            }
            Text(m.t("localeHint")).classes("subtle")
            HStack(spacing = 16) {
                Text(m.t("sample"))
                RepeatButton("−") { if (m.count > 0) m.count-- }.width(40)
                Text { m.count.toString() }.bold()
                RepeatButton("+") { m.count++ }.width(40).id("count-plus")
                Spacer()
                Text { m.strings.plural("plural", m.count) }.classes("pill").id("plural")
            }
        }.classes("panel").expanded()
    }
}
