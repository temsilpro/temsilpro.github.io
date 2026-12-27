A=app/build/outputs/apk/debug/app-debug.apk; P=io.github.temsilpro
adb install -r $A > out/kurulum.txt 2>&1
adb logcat -c; adb shell am start -W -n $P/.MainActivity; sleep 25; adb exec-out screencap -p > out/1.png
adb shell am force-stop $P; adb shell pm clear $P; adb shell svc wifi disable; adb shell svc data disable; sleep 8
adb shell am start -W -n $P/.MainActivity; sleep 20; adb exec-out screencap -p > out/2-internetsiz.png
adb shell pidof $P > out/pid.txt; adb logcat -d -b crash > out/crash.txt
