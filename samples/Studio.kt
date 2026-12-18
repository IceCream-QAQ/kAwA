package samples

import AwAUI.Platform.DataTransfer
import AwAUI.UI.ScrollAlignment
import awaui.kotlin.*

private class Session {
    var selected by state(0)
    var expanded by state(false)
    var bounce by state(true)
    var x by state(0.0)
    var y by state(0.0)

    fun reset() {
        selected = 0
        expanded = false
        bounce = true
        x = 0.0
        y = 0.0
    }
}

class Studio : View() {
    private val session = Session()

    override fun body() = ui {
        Environment(session) {
            NavigationStack(initial = "editor") {
                route("editor") { Editor() }
                route<Int>("palette") { PalettePage(it) }
            }
        }
    }
}

private class Editor : View() {
    private var showHelp by state(false)
    private var showReset by state(false)
    private var showAbout by state(false)

    override fun body() = ui {
        val session = environment<Session>()
        VStack(spacing = 22) {
            HStack(spacing = 12) {
                Canvas { planet(palettes[0]) }.size(42).background(sky).cornerRadius(13)
                    .onLongPressGesture { showHelp = true }
                Text("星轨").fontSize(27).bold()
                Text("动效工作室").foregroundColor(Color.secondary).fontSize(15)
                Spacer()
                Button("玩法说明") { showHelp = true }.id("help").buttonStyle(ButtonStyle.quiet)
                Button("关于") { showAbout = !showAbout }.id("about")
                    .popover(::showAbout) {
                        Text("使用 kAwA 构建").bold()
                        Text("基于 Kotlin、.NET 和 AwAUI").foregroundColor(Color.secondary)
                        Button("关闭") { showAbout = false }.id("close-about")
                    }
                Button("重置") { showReset = true }.id("reset-studio")
                    .alert("重置场景？", ::showReset) {
                        Text("配色、位置和动效将恢复初始设置。")
                        HStack(spacing = 10) {
                            Spacer()
                            Button("取消") { showReset = false }.id("cancel")
                            Button("重置") { session.reset() }.id("confirm").buttonStyle(ButtonStyle.danger)
                        }
                    }
            }
            HStack(spacing = 18) {
                Stage().expanded().fillHeight()
                Controls().width(258).fillHeight()
            }.expanded()
            Dialog("玩法说明", ::showHelp) {
                Text("拖动行星调整位置。")
                Text("双击星空或点击「播放动画」让行星倾斜。")
                Text("点选配色，或把色块拖到星空中。")
                Button("知道了") { showHelp = false }.id("close-help").buttonStyle(ButtonStyle.primary)
            }
        }.page()
    }
}

private class Stage : View() {
    override fun body() = ui {
        val session = environment<Session>()
        val selection = session.selected
        val palette = palettes[selection]
        VStack {
            HStack(spacing = 8) {
                Circle().size(8).fill(mint)
                Text("实时预览").fontSize(12).bold().foregroundColor(mint)
                Spacer()
                Text("0${selection + 1}  /  03").fontSize(13).foregroundColor(Color("#b5cec8"))
            }
            ZStack {
                Canvas { stars() }.fillWidth().fillHeight()
                Canvas(version = selection) { planet(palette) }
                    .id("planet").size(294)
                    .scaleEffect { if (session.expanded) 1.13 else .96 }
                    .rotationEffect { if (session.expanded) 42.0 else 0.0 }
                    .animation(if (session.bounce) Animation.spring() else Animation.easeInOut(.6))
                    .offset({ session.x }, { session.y })
            }.expanded()
                .id("sky")
                .onDoubleTapGesture { session.expanded = !session.expanded }
                .onDrag {
                    session.x = (session.x + it.Delta.X).coerceIn(-80.0, 80.0)
                    session.y = (session.y + it.Delta.Y).coerceIn(-48.0, 48.0)
                }
                .onDrop({ data -> palettes.any { it.name == data.Text } }) { event ->
                    session.selected = palettes.indexOfFirst { it.name == event.Data.Text }
                }
            HStack {
                Text(palette.name).fontSize(20).bold().foregroundColor(Color.white).id("palette-name")
                Spacer()
                Text("拖动行星调整位置").foregroundColor(Color("#b5cec8")).fontSize(13)
            }
        }.padding(22).cornerRadius(22).background(sky).css("overflow:hidden")
    }
}

private class Controls : View() {
    private var motionSheet by state(false)

    override fun body() = ui {
        val session = environment<Session>()
        val nav = navigator
        VStack(spacing = 10) {
            HStack {
                Text("配色方案").fontSize(20).bold()
                Spacer()
                Button("详情") { nav.push("palette", session.selected) }
                    .id("details").buttonStyle(ButtonStyle.quiet)
                    .tooltip("查看配色详情")
            }
            ForEach(palettes, key = Palette::name) { palette ->
                val index = palettes.indexOf(palette)
                Button(action = { session.selected = index }) {
                    HStack(spacing = 10) {
                        Circle().size(22).fill(palette.mid)
                        Text(palette.name)
                        Spacer()
                        Circle().size(9).fill { if (session.selected == index) Color.green else Color("#e7eeeb") }
                    }.fillWidth()
                }.id("swatch-$index").height(46)
                    .classes { if (session.selected == index) "swatch selected" else "swatch" }
                    .draggable { DataTransfer().apply { Text = palette.name } }
            }
            Spacer()
            Button(action = { motionSheet = true }) {
                HStack {
                    Text("动效").bold()
                    Spacer()
                    Text { if (session.bounce) "弹性  ›" else "平滑  ›" }.foregroundColor(Color.secondary)
                }.fillWidth()
            }.id("motion").classes("motion")
            Button(action = { session.expanded = !session.expanded }) {
                Text { if (session.expanded) "还原姿态" else "播放动画" }.bold()
            }.id("animate").height(48).buttonStyle(ButtonStyle.primary)
            Sheet(::motionSheet) {
                Text("动效").font(Font.title).bold()
                Text("选择行星的运动方式。")
                Grid(columns = 2, spacing = 12) {
                    Button("弹性") { session.bounce = true; motionSheet = false }.id("spring")
                    Button("平滑") { session.bounce = false; motionSheet = false }.id("smooth")
                }
            }
        }.background(Color.white).cornerRadius(22).padding(20)
    }
}

private class PalettePage(private val index: Int) : View() {
    private val scroll = scrollController()
    private val last = ref()

    override fun body() = ui {
        val nav = navigator
        val palette = palettes[index]
        VStack(spacing = 18) {
            HStack(spacing = 16) {
                Button("‹  返回") { nav.pop() }.id("back")
                Text(palette.name).font(Font.title).bold().id("palette-title")
                Spacer()
                Button("回到顶部") { scroll.scrollTo(0.0) }.id("first-color")
                Button("跳到底部") { last.Current?.let { scroll.scrollIntoView(it, ScrollAlignment.End) } }.id("last-color")
            }
            ScrollView(scroll, spacing = 12) {
                val names = listOf("高光色", "主色", "阴影色", "星环色")
                val colors = listOf(palette.light, palette.mid, palette.shade, palette.ring)
                for (i in colors.indices) {
                    val row = HStack(spacing = 24) {
                        VStack {}.width(190).fillHeight().background(colors[i]).cornerRadius(14)
                        Text(names[i]).fontSize(19).bold()
                        Spacer()
                        SelectableText(colors[i].css).fontSize(18).foregroundColor(Color.secondary)
                    }.height(146).background(Color.white).padding(14).cornerRadius(18).css("flex-shrink:0")
                    if (i == colors.lastIndex) row.ref(last)
                }
            }.id("palette-scroll").expanded()
        }.page()
    }
}
