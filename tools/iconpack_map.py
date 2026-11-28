#!/usr/bin/env python3
"""Generate the icon-pack XML (appfilter + drawable list) from the app mapping below.

Edit MAPPING to change which icon an app gets, then run:  python3 tools/iconpack_map.py
Icons default to the "main" colourway. Components that aren't installed are simply ignored by launchers.
"""
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
COLOURS = [("main", "Main colours"), ("bw", "Black &amp; white"), ("bluepurple", "Blue &amp; purple"),
           ("greenred", "Green &amp; red"), ("redgrey", "Red &amp; grey")]
ICON_COUNT = 63
DEFAULT_COLOUR = "main"

# icon number -> list of launcher components (package/activity)
MAPPING = {
    39: ["com.google.android.dialer/com.google.android.dialer.extensions.GoogleDialtactsActivity",
         "com.android.dialer/com.android.dialer.main.impl.MainActivity"],                      # Phone
    29: ["com.google.android.apps.messaging/com.google.android.apps.messaging.ui.ConversationListActivity"],  # Messages
    28: ["com.google.android.gm/com.google.android.gm.ConversationListActivityGmail"],          # Gmail
    58: ["com.google.android.contacts/com.android.contacts.activities.PeopleActivity",
         "com.android.contacts/com.android.contacts.activities.PeopleActivity"],                # Contacts
    61: ["com.nothing.camera/com.android.camera.CameraLauncher",
         "com.nothing.camera/com.android.camera.Camera",
         "com.google.android.GoogleCamera/com.android.camera.CameraLauncher"],                   # Camera
    18: ["com.google.android.apps.photos/com.google.android.apps.photos.home.HomeActivity"],    # Photos
    32: ["com.android.chrome/com.google.android.apps.chrome.Main"],                             # Chrome
    53: ["com.google.android.apps.maps/com.google.android.maps.MapsActivity"],                  # Maps
    36: ["com.google.android.deskclock/com.android.deskclock.DeskClock"],                       # Clock
    17: ["com.google.android.calendar/com.android.calendar.AllInOneActivity"],                  # Calendar
    3:  ["com.nothing.weather/com.nothing.weather.MainActivity"],                               # Weather
    50: ["com.google.android.calculator/com.android.calculator2.Calculator"],                  # Calculator
    54: ["com.google.android.keep/com.google.android.keep.activities.BrowseActivity"],         # Keep / notes
    47: ["com.android.settings/com.android.settings.Settings"],                                 # Settings
    62: ["com.google.android.apps.nbu.files/com.google.android.apps.nbu.files.home.HomeActivity",
         "com.google.android.documentsui/com.android.documentsui.LauncherActivity"],            # Files
    40: ["com.android.vending/com.android.vending.AssetBrowserActivity"],                      # Play Store
    56: ["com.google.android.apps.walletnfcrel/com.google.commerce.tapandpay.android.wallet.WalletActivity"],  # Wallet
    12: ["com.google.android.apps.bard/com.google.android.apps.bard.shellapp.BardEntryPointActivity",
         "com.google.android.googlequicksearchbox/com.google.android.googlequicksearchbox.SearchActivity"],     # Gemini / Google
    8:  ["com.spotify.music/com.spotify.music.MainActivity",
         "com.google.android.apps.youtube.music/com.google.android.apps.youtube.music.activities.MusicActivity"],  # Music
    20: ["com.google.android.youtube/com.google.android.youtube.app.honeycomb.Shell$HomeActivity"],  # YouTube
    43: ["com.netflix.mediaclient/com.netflix.mediaclient.ui.launch.UIWebViewActivity"],        # Netflix
    63: ["com.instagram.android/com.instagram.mainactivity.LauncherActivity",
         "com.instagram.android/com.instagram.mainactivity.InstagramMainActivity"],             # Instagram
    38: ["com.whatsapp/com.whatsapp.home.ui.HomeActivity", "com.whatsapp/com.whatsapp.Main"],   # WhatsApp
    35: ["com.facebook.katana/com.facebook.katana.LoginActivity"],                              # Facebook
    31: ["com.zhiliaoapp.musically/com.ss.android.ugc.aweme.splash.SplashActivity"],            # TikTok
    4:  ["com.google.android.apps.fitness/com.google.android.apps.fitness.welcome.WelcomeActivity"],  # Fitness
    2:  ["com.knightsinclair.phonethemes/com.knightsinclair.phonethemes.MainActivity"],         # this app
}


def name(colour, n):
    return f"icon_{colour}_{n:02d}"


def main():
    lines = ['<?xml version="1.0" encoding="utf-8"?>', "<resources>",
             '    <iconback img1="" />', '    <scale factor="1.0" />']
    for n, comps in sorted(MAPPING.items()):
        for c in comps:
            lines.append(f'    <item component="ComponentInfo{{{c}}}" drawable="{name(DEFAULT_COLOUR, n)}" />')
    lines.append("</resources>")
    appfilter = "\n".join(lines) + "\n"
    (ROOT / "app/src/main/res/xml").mkdir(parents=True, exist_ok=True)
    (ROOT / "app/src/main/assets").mkdir(parents=True, exist_ok=True)
    (ROOT / "app/src/main/res/xml/appfilter.xml").write_text(appfilter)
    (ROOT / "app/src/main/assets/appfilter.xml").write_text(appfilter)

    d = ['<?xml version="1.0" encoding="utf-8"?>', "<resources>", "    <version>1</version>"]
    for key, title in COLOURS:
        d.append(f'    <category title="{title}" />')
        d += [f'    <item drawable="{name(key, n)}" />' for n in range(1, ICON_COUNT + 1)]
    d.append("</resources>")
    drawable = "\n".join(d) + "\n"
    (ROOT / "app/src/main/res/xml/drawable.xml").write_text(drawable)
    (ROOT / "app/src/main/assets/drawable.xml").write_text(drawable)
    print("icon pack xml written")


if __name__ == "__main__":
    main()
