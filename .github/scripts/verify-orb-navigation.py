"""Check the navigation resource contract before compilation."""
from pathlib import Path
import xml.etree.ElementTree as ET

res = Path("app/src/main/res")
android = "{http://schemas.android.com/apk/res/android}"
app = "{http://schemas.android.com/apk/res-auto}"
def find_id(root, name):
    return next(n for n in root.iter() if n.get(android + "id", "").split("/")[-1] == name)
def read(path):
    return ET.parse(res / path).getroot()

phone = read("layout/activity_main.xml")
tv = read("layout/activity_main_tv.xml")
for root in (phone, tv):
    dock = find_id(root, "nav_dock_container")
    nav = find_id(root, "nav_view")
    assert nav in list(dock), "Expected navigation inside dock wrapper"
    assert find_id(root, "nav_rail_view") is not None
    assert dock.get(app + "layout_constraintBottom_toBottomOf") == "parent"

nav = find_id(phone, "nav_view")
assert nav.get(app + "menu") == "@menu/nimiflow_bottom_nav"
assert nav.get(app + "labelVisibilityMode") == "selected"
assert nav.get(app + "itemActiveIndicatorStyle") == "@style/NimiflowOrbIndicator"
assert find_id(phone, "cast_mini_controller_holder").get(app + "layout_constraintBottom_toTopOf") == "@id/nav_dock_container"
menu = read("menu/nimiflow_bottom_nav.xml")
assert [x.get(android + "id").split("/")[-1] for x in menu.findall("item")] == [
    "navigation_home", "navigation_search", "navigation_library", "navigation_downloads", "navigation_settings"
]
for path in ("values/nimiflow_navigation.xml", "drawable/nimiflow_orb_dock_background.xml",
             "color/nimiflow_orb_icon.xml", "color/nimiflow_orb_label.xml"):
    read(path)
print("Floating Orb navigation resource contract passed.")
