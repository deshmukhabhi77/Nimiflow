"""Fail closed if the phone cinema layout loses a retained navigation or resume control."""
from pathlib import Path
import xml.etree.ElementTree as ET

res = Path("app/src/main/res")
android = "{http://schemas.android.com/apk/res/android}"
app = "{http://schemas.android.com/apk/res-auto}"
def read(path):
    return ET.parse(res / path).getroot()
def find(root, name):
    return next(x for x in root.iter() if x.get(android + "id", "").split("/")[-1] == name)

header = read("layout/fragment_home_head.xml")
stage = find(header, "home_cinema_stage")
assert find(stage, "home_preview_viewpager").tag == "androidx.viewpager2.widget.ViewPager2"
assert find(header, "home_padding") in list(header), "Search/account header must not disappear with an empty carousel"
for key in ("home_search", "home_head_profile_pic", "home_cinema_title", "home_cinema_tags",
            "home_preview_play", "home_preview_bookmark", "home_preview_info", "home_cinema_previous",
            "home_cinema_next", "home_cinema_dots", "home_watch_child_recyclerview", "home_bookmarked_child_recyclerview"):
    find(header, key)
for key in ("home_cinema_previous", "home_cinema_next"):
    assert find(header, key).get(android + "contentDescription"), key
poster = read("layout/home_scroll_view.xml")
assert find(poster, "cinema_poster_card").tag == "com.google.android.material.card.MaterialCardView"
find(poster, "home_scroll_preview")
resume = read("layout/nimiflow_cinema_resume_card.xml")
for key in ("background_card", "imageView", "imageText", "episode_text", "search_item_download_play", "watchProgress"):
    find(resume, key)
assert find(resume, "watchProgress").tag.endswith("LinearProgressIndicator")
home = read("layout/fragment_home.xml")
for key in ("home_master_recycler", "home_api_fab", "home_random", "home_loading_error"):
    find(home, key)
print("Orb Cinema phone layout and retained controls verified.")
