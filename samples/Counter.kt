package samples

import awaui.kotlin.*

private data class StepProps(val symbol: String, val action: () -> Unit)

private class StepButton(symbol: String, action: () -> Unit) :
    KComponent<StepProps>(StepProps(symbol, action)) {
    override fun body() = ui {
        Button(action = props.action) {
            Text(props.symbol).fontSize(30)
        }
    }
}

class Counter : View() {
    var count by state(0)
    private val negative by computed { count < 0 }
    var builds = 0
        private set

    override fun body() = ui {
        builds++

        VStack {
            HStack {
                Text("计数器").font(Font.title).bold()
                Spacer()
                Button("清零") { count = 0 }
                    .id("reset")
                    .buttonStyle(ButtonStyle.quiet)
            }

            Spacer()
            Text { "$count" }
                .id("value")
                .fontSize(84)
                .foregroundColor { if (negative) Color.red else ink }
                .bold()
                .centered()
            Spacer()

            Grid(columns = 2, spacing = 12) {
                StepButton("−") { count-- }
                    .id("minus")
                    .accessibilityLabel("减一")
                    .step()
                StepButton("+") { count++ }
                    .id("plus")
                    .accessibilityLabel("加一")
                    .step()
                    .buttonStyle(ButtonStyle.primary)
            }
        }
        .page()
    }
}

private fun StepButton.step() = height(62).cornerRadius(16)
