"""Drives the app with adb and saves a real screenshot of each screen."""
import re
import subprocess
import time
import xml.etree.ElementTree as ET

OUT = "ci-output"
APK = "NavDrawerWithRoom/app/build/outputs/apk/debug/app-debug.apk"


def adb(*args, binary=False):
    return subprocess.run(["adb", *args], check=True, capture_output=True, text=not binary).stdout


def nodes():
    adb("shell", "uiautomator", "dump", "/sdcard/ui.xml")
    return list(ET.fromstring(adb("exec-out", "cat", "/sdcard/ui.xml")).iter("node"))


def center(node):
    x1, y1, x2, y2 = map(int, re.findall(r"\d+", node.get("bounds")))
    return (x1 + x2) // 2, (y1 + y2) // 2


def find(label, last=False, timeout=60):
    end = time.time() + timeout
    while time.time() < end:
        try:
            tree = nodes()
        except subprocess.CalledProcessError:
            time.sleep(2)
            continue
        hits = [n for n in tree if label in (n.get("text"), n.get("content-desc"))]
        if hits:
            return center(hits[-1 if last else 0])
        # A slow emulator sometimes shows a "not responding" dialog.
        for n in tree:
            if n.get("text") == "Wait":
                tap_at(center(n))
        time.sleep(1)
    raise RuntimeError(f"Not found on screen: {label}")


def tap_at(point):
    adb("shell", "input", "tap", str(point[0]), str(point[1]))
    time.sleep(2)


def tap(label, last=False):
    tap_at(find(label, last))


def shot(name):
    time.sleep(2)
    with open(f"{OUT}/{name}.png", "wb") as f:
        f.write(adb("exec-out", "screencap", "-p", binary=True))
    print("saved", name)


def drawer(item):
    tap("Open menu")
    tap(item, last=True)


def run():
    adb("shell", "settings", "put", "secure", "stylus_handwriting_enabled", "0")
    adb("install", "-r", APK)
    adb("shell", "am", "start", "-W", "-n", "com.example.myapp/.MainActivity")
    find("Apple")
    for _ in range(3):
        tap("Add to favorites")
    shot("02-all-words")

    tap("Open menu")
    shot("01-drawer")
    tap("All words", last=True)

    tap("Category")
    shot("03-category")
    tap("A–Z")

    tap("Apple")
    shot("06-card-front")
    tap("Apple")
    shot("07-card-back")
    tap("Back")
    tap("Bread")
    tap("Back")

    tap("Search words and phrases")
    adb("shell", "input", "text", "dzien")
    find("Good morning")
    shot("04-search")
    tap("Clear search")

    drawer("Add word")
    # Submit the empty form to show validation. The title and the closed drawer
    # use the same text, so pick the match that sits on screen below the top bar.
    button = [center(n) for n in nodes() if n.get("text") == "Add word"]
    tap_at(max((p for p in button if 0 < p[0] < 1080), key=lambda p: p[1]))
    find("This field is required", timeout=15)
    shot("05-add-word")

    drawer("Favorites")
    shot("08-favorites")
    drawer("Recently used")
    shot("09-recent")


try:
    run()
except Exception:
    shot("failure")
    with open(f"{OUT}/crash.log", "w") as f:
        f.write(adb("logcat", "-d", "-b", "crash"))
    raise
