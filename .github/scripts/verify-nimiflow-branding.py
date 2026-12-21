"""Validate icon and splash wiring/dimensions for the Cinema Wolf release."""
from pathlib import Path
import struct
import xml.etree.ElementTree as ET
p = Path("app/src/main/res")
a = "{http://schemas.android.com/apk/res/android}"
manifest = ET.parse("app/src/main/AndroidManifest.xml").getroot().find("application")
assert manifest.attrib[a+"icon"] == "@mipmap/ic_launcher"
assert manifest.attrib[a+"roundIcon"] == "@mipmap/ic_launcher_round"
assert manifest.attrib[a+"banner"] == "@drawable/nimiflow_tv_banner"
assert ET.parse(p/"values/nimi_brand_colors.xml").getroot().find("color").text == "#000000"
for version in (26,33):
    for name in ("ic_launcher","ic_launcher_round"):
        root = ET.parse(p/f"mipmap-anydpi-v{version}"/f"{name}.xml").getroot()
        assert root.tag == "adaptive-icon"
        assert root.find("background").attrib[a+"drawable"] == "@color/nimi_brand_black"
        assert root.find("foreground").attrib[a+"drawable"] == "@drawable/ic_nimi_foreground"
        if version == 33:
            assert root.find("monochrome").attrib[a+"drawable"] == "@drawable/ic_nimi_monochrome"
for density, legacy, adaptive, splash in zip(("mdpi","hdpi","xhdpi","xxhdpi","xxxhdpi"),(48,72,96,144,192),(108,162,216,324,432),(288,432,576,864,1152)):
    for path, n in [(p/f"mipmap-{density}"/"ic_launcher.png",legacy),(p/f"mipmap-{density}"/"ic_launcher_round.png",legacy),(p/f"drawable-{density}"/"ic_nimi_foreground.png",adaptive),(p/f"drawable-{density}"/"ic_nimi_monochrome.png",adaptive),(p/f"drawable-{density}"/"nimi_splash_icon.png",splash)]:
        header = path.read_bytes()[:24]
        assert header[:8] == b"\x89PNG\r\n\x1a\n", path
        assert struct.unpack(">II",header[16:24]) == (n,n), path
theme = ET.parse(p/"values/styles.xml").getroot().find("style[@name='AppTheme']")
attrs = {x.attrib["name"]: x.text for x in theme.findall("item")}
assert attrs["android:windowSplashScreenBackground"] == "@color/nimi_brand_black"
assert attrs["android:windowSplashScreenAnimatedIcon"] == "@drawable/nimi_splash_icon"
assert attrs["android:windowBackground"] == "@drawable/splash_background"
assert ET.parse(p/"drawable/splash_background.xml").getroot().find("item").attrib[a+"drawable"] == "@color/nimi_brand_black"
print("Cinema Wolf branding resource contract passed.")
