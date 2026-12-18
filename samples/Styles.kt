package samples

import AwAUI.UI.Div
import AwAUI.UI.Node
import AwAUI.UI.Text
import awaui.kotlin.*

internal val ink = Color("#163f37")

internal fun Div.page() = fillWidth()
    .fillHeight()
    .padding(28)
    .background(Color("#f6f7f2"))
    .foregroundColor(ink)
    .font(Font.body)

internal fun <N : Node> N.card(): N = padding(12)
    .background(Color.white)
    .cornerRadius(14)
    .border(Color("#e3e8e0"))
    .css("flex-shrink:0")

internal fun Text.centered() = css("text-align:center")

internal enum class ButtonStyle { standard, primary, quiet, finished, danger }

internal fun <N : Node> N.buttonStyle(style: ButtonStyle): N = classes(style.name)

const val css = """
* { font-family: "PingFang SC", "Hiragino Sans GB", "Microsoft YaHei", "Noto Sans CJK SC", "DejaVu Sans", sans-serif; }
button {
    height: 38px; padding: 0 14px; border: none; border-radius: 10px;
    background-color: #deece5; color: #145045; font-size: 14px;
    display: flex; align-items: center; justify-content: center; cursor: pointer;
}
button:hover { background-color: #c8ded4; }
.primary { background-color: #126757; color: #ffffff; }
.primary:hover { background-color: #0c5345; }
.primary:disabled { background-color: #dae5df; color: #52685f; cursor: default; }
.quiet { color: #546b65; background-color: transparent; }
.quiet:hover { background-color: #e7ebe5; }
.finished { color: #546b65; background-color: #eff2ee; }
.finished:hover { background-color: #dce6df; }
.danger { background-color: #fbe3df; color: #9b3026; }
.danger:hover { background-color: #f7cfc9; }
input {
    height: 42px; padding: 0 14px; font-size: 15px; color: #163f37;
    border: 1px solid #c8d5cf; border-radius: 10px; background-color: #ffffff;
}
input:focus { border-color: #126757; }
.taskName { margin-left: 4px; }
.done { color: #71827d; text-decoration: line-through; }
.swatch { border: 1px solid #e2eae7; background-color: #ffffff; }
.swatch:hover { background-color: #edf5f1; }
.swatch.selected { border: 1px solid #258676; background-color: #ebf6f1; }
.motion { height: 44px; color: #163f37; background-color: #f3f5f2; }
.motion:hover { background-color: #e4eee8; }
"""
