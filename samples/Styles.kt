package samples

const val css = """
.page {
    width: 100%; height: 100%; padding: 28px; gap: 20px;
    background-color: #f6f7f2; color: #163f37; font-size: 15px;
    font-family: "DejaVu Sans", sans-serif;
}
.header { align-items: center; gap: 12px; }
.title { font-size: 25px; font-weight: 700; }
button {
    height: 38px; padding: 0 14px; border: none; border-radius: 10px;
    background-color: #deece5; color: #145045; font-size: 14px;
    display: flex; align-items: center; justify-content: center; cursor: pointer;
}
button:hover { background-color: #c8ded4; }
.primary { background-color: #126757; color: #ffffff; }
.primary:hover { background-color: #0c5345; }
.quiet { color: #546b65; background-color: transparent; }
.quiet:hover { background-color: #e7ebe5; }
.counter { justify-content: space-between; }
.number { font-size: 84px; font-weight: 700; text-align: center; }
.controls { gap: 12px; }
.step { flex: 1; font-size: 30px; height: 62px; border-radius: 16px; }
.todo { gap: 22px; }
.summary { font-size: 14px; color: #546b65; }
.composer { gap: 10px; }
input {
    flex: 1; height: 42px; padding: 0 14px; font-size: 15px; color: #163f37;
    border: 1px solid #c8d5cf; border-radius: 10px; background-color: #ffffff;
}
input:focus { border-color: #126757; }
.composer button { height: 42px; padding: 0 22px; }
.list { flex: 1; overflow-y: auto; gap: 10px; }
.task {
    align-items: center; gap: 10px; background-color: #ffffff; padding: 12px;
    border-radius: 14px; border: 1px solid #e3e8e0; flex-shrink: 0;
}
.taskName { flex: 1; margin-left: 4px; }
.done { color: #71827d; text-decoration: line-through; }
.status { width: 72px; }
.finished { color: #546b65; background-color: #eff2ee; }
.danger { background-color: #fbe3df; color: #9b3026; }
.empty { padding: 40px; color: #546b65; text-align: center; }
"""
