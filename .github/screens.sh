#!/usr/bin/env bash
# Opens each screen of the debug app on the emulator and saves a screenshot (run by screens.yml)
set -u
PKG=com.inoutin.android.debug
API=https://inoutin.com/api/app/v1
OUT=screens
mkdir -p "$OUT"
adb install -r app/build/outputs/apk/debug/app-debug.apk
for s in window_animation_scale transition_animation_scale animator_duration_scale; do adb shell settings put global $s 0; done
adb shell settings put global hide_error_dialogs 1
sleep 25 # let the launcher settle after boot
clear_dialogs() { adb shell am broadcast -a android.intent.action.CLOSE_SYSTEM_DIALOGS > /dev/null 2>&1; }

pick() { python3 -c "import json,sys
try:
    d=json.load(sys.stdin); print($1)
except Exception:
    print(0)"; }
SEARCH=$(curl -s --max-time 20 "$API/search?q=goa" || echo '{}')
DEST=$(echo "$SEARCH" | pick "d['destinations'][0]['id']")
THING=$(echo "$SEARCH" | pick "d['things'][0]['id']")
REST=$(curl -s --max-time 20 "$API/destinations/$DEST" | pick "d['restaurants'][0]['id']")
POST=$(curl -s --max-time 20 "$API/blog" | pick "d['items'][0]['slug']")
echo "dest=$DEST thing=$THING rest=$REST post=$POST" | tee "$OUT/ids.txt"

shot() { # name route [wait]
  adb shell "am start -W -a android.intent.action.VIEW -d 'inoutin-debug://open/$2' $PKG" > /dev/null
  sleep "${3:-8}"
  clear_dialogs; sleep 1
  adb exec-out screencap -p > "$OUT/$1.png"
}
scroll() { adb shell input swipe 540 1900 540 700 350; sleep 2; clear_dialogs; adb exec-out screencap -p > "$OUT/$1.png"; }

adb shell am start -W -n "$PKG/com.inoutin.app.MainActivity" > /dev/null; sleep 10
clear_dialogs; adb exec-out screencap -p > "$OUT/01-home.png"; scroll 02-home-scrolled
shot 03-explore explore
shot 04-search search 4
adb shell input text "goa"; sleep 5; adb exec-out screencap -p > "$OUT/05-search-goa.png"
shot 06-destination "dest/$DEST" 9; scroll 07-destination-more; scroll 08-destination-more2
shot 09-thing "thing/$THING" 9; scroll 10-thing-more
shot 11-restaurant "rest/$REST" 9; scroll 12-restaurant-more
shot 13-plan "plan?dest=$DEST&name=Goa"
scroll 14-plan-more
shot 15-dayout dayout
shot 16-trips trips
shot 17-account account
shot 18-blog blog 9
shot 19-post "post/$POST" 10; scroll 20-post-more
shot 21-reviews "reviews/destination/$DEST?name=Goa" 9
shot 22-write "write/destination/$DEST?name=Goa" 6
# a real trip: build one on the live site, then open it
TRIP=$(curl -s --max-time 60 -H 'Content-Type: application/json' -d "{\"dest\":{\"id\":$DEST},\"days\":2,\"who\":\"couple\",\"vibe\":[\"beach\"],\"pace\":\"balanced\"}" "$API/trips" | pick "d['token']")
echo "trip=$TRIP" >> "$OUT/ids.txt"
shot 23-trip "trip/$TRIP" 10; scroll 24-trip-more; scroll 25-trip-more2
adb shell "cmd uimode night yes"; sleep 2
shot 26-home-dark home 8
shot 27-destination-dark "dest/$DEST" 9
ls -la "$OUT"
