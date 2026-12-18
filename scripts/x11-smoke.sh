#!/usr/bin/env bash
# Optional native test. Run each sample in its own process on an isolated X server.
set -euo pipefail
cd "$(dirname "$0")/.."
export AWAUI_LINUX_BACKEND=x11
xvfb-run -a -s '-screen 0 1280x800x24 -dpi 96' python3 - <<'PY'
import subprocess
import time
from Xlib import X, display, protocol
from Xlib.ext import xtest

d = display.Display()
screen = d.screen().root
name_atoms = [d.intern_atom(name) for name in ("_NET_WM_NAME", "WM_NAME")]


def wait_for(predicate, message):
    for _ in range(150):
        if process.poll() is not None:
            raise RuntimeError(f"{sample} exited early ({process.returncode})")
        value = predicate()
        if value:
            return value
        time.sleep(0.1)
    raise TimeoutError(message)


def mapped():
    for w in screen.query_tree().children:
        for atom in name_atoms:
            prop = w.get_full_property(atom, X.AnyPropertyType)
            if prop and prop.format == 8 and bytes(prop.value).rstrip(b"\0") == title.encode("utf-8"):
                if w.get_attributes().map_state == X.IsViewable:
                    return w


# Click + / Reverse order. Inspect only the number / first title, away from hover.
for sample, title, point, region in [
    ("counter", "计数器", (272, 260), (125, 100, 130, 92)),
    ("todo", "我的任务", (550, 48), (125, 162, 200, 44)),
]:
    process = subprocess.Popen(["dotnet", "samples/bin/Debug/net10.0/Samples.dll", sample, "--window"])
    try:
        window = wait_for(mapped, f"no mapped {title} window")
        g = window.get_geometry()

        def pixels():
            return window.get_image(*region, X.ZPixmap, 0xffffffff).data

        def painted():
            data = pixels()
            return data if len(set(data)) > 10 else None

        before = wait_for(painted, "no text drawn")
        xtest.fake_input(d, X.MotionNotify, x=g.x + point[0], y=g.y + point[1])
        xtest.fake_input(d, X.ButtonPress, 1)
        xtest.fake_input(d, X.ButtonRelease, 1)
        d.sync()
        wait_for(lambda: pixels() != before, "label pixels unchanged after click")
        window.send_event(protocol.event.ClientMessage(
            window=window, client_type=d.intern_atom("WM_PROTOCOLS"),
            data=(32, [d.intern_atom("WM_DELETE_WINDOW"), X.CurrentTime, 0, 0, 0])))
        d.flush()
        status = process.wait(timeout=10)
        if status != 0:
            raise RuntimeError(f"{sample} exit code {status}")
        print(f"PASS X11 {title} {g.width}x{g.height}, mapped, painted, clicked, repainted, closed")
    finally:
        if process.poll() is None:
            process.kill()
            process.wait()
d.close()
PY
