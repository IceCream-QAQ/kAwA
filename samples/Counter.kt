package samples

import AwAUI.UI.Component
import AwAUI.UI.Node
import awaui.kotlin.Modifier
import awaui.kotlin.getValue
import awaui.kotlin.setValue
import awaui.kotlin.state
import awaui.kotlin.ui

class Counter : Component() {
    var count by state(0)
    var builds = 0
        private set

    override fun Build(): Node {
        builds++
        return ui {
            column(Modifier(classes = "page counter")) {
                row(Modifier(classes = "header")) {
                    text("Counter", Modifier(classes = "title"))
                    spacer()
                    button("Reset", Modifier(id = "reset", classes = "quiet")) { count = 0 }
                }
                text(Modifier(id = "value", classes = "number")) { "$count" }
                row(Modifier(classes = "controls")) {
                    button("−", Modifier(id = "minus", classes = "step")) { count-- }
                    button("+", Modifier(id = "plus", classes = "step primary")) { count++ }
                }
            }
        }
    }
}
