@echo off

CALL gradlew packageUberJarForCurrentOS packageReleaseDistributionForCurrentOS

set SRC=main-release\app\Yobidashi4

robocopy "%SRC%\app" "app" /E /MT
robocopy "%SRC%\runtime" "runtime" /E /MT
copy "%SRC%\Yobidashi4.exe" . /Y

pause