adb install -r app-debug.apk 2>&1 | sed "s/^/RES api$1 install: /"
adb logcat -c
adb shell am start -W -n com.qazan.app/.MainActivity | grep -E 'Status|Error' | sed "s/^/RES api$1 /"
sleep 20
echo "RES api$1 pid: $(adb shell pidof com.qazan.app)"
for i in 1 2 3; do adb shell uiautomator dump /sdcard/w.xml >/dev/null 2>&1 && break; sleep 3; done
echo "RES api$1 screen: $(adb shell cat /sdcard/w.xml | grep -oE 'text="[^"]+"' | tr '\n' ' ' | cut -c1-400)"
adb logcat -d | grep -E 'AndroidRuntime|FirebaseApp|FirebaseInit' | head -40 | sed "s/^/RES api$1 log: /"
