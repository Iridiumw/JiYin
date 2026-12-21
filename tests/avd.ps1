$ErrorActionPreference = 'Stop'
Set-Location (Split-Path $PSScriptRoot -Parent)
$base=Join-Path $env:TEMP 'JiYinAndroid16Test'
$target=(Resolve-Path .\tools).Path
$env:ANDROID_SDK_ROOT="$base\sdk"
$env:ANDROID_HOME="$base\sdk"
$env:ANDROID_USER_HOME="$base\home"
$env:ANDROID_EMULATOR_HOME="$base\home"
$env:ANDROID_AVD_HOME="$base\home\avd"
$env:ANDROID_ADB_SERVER_PORT="5043"
$env:Path="$base\sdk\platform-tools;$env:Path"
if(!(Test-Path "$base\sdk")){
 New-Item -ItemType Directory -Path "$base\home\avd\JiYin.avd" -Force | Out-Null
 New-Item -ItemType Junction -Path "$base\sdk" -Target $target | Out-Null
}
if((Get-Item -LiteralPath "$base\sdk").Target -ne $target){throw 'path mismatch'}
if(!(Test-Path "$base\home\avd\JiYin.ini")){
 @"
avd.ini.encoding=UTF-8
path=$base\home\avd\JiYin.avd
target=android-36
"@ | Set-Content -Path "$base\home\avd\JiYin.ini" -Encoding ascii
 @"
AvdId=JiYin
PlayStore.enabled=false
abi.type=x86_64
avd.ini.displayname=JiYin
avd.ini.encoding=UTF-8
disk.dataPartition.size=2G
hw.audioInput=no
hw.audioOutput=no
hw.camera.back=none
hw.camera.front=none
hw.cpu.arch=x86_64
hw.cpu.ncore=2
hw.dPad=no
hw.gps=no
hw.gpu.enabled=yes
hw.gpu.mode=swiftshader
hw.keyboard=yes
hw.lcd.density=320
hw.lcd.height=1640
hw.lcd.width=784
hw.mainKeys=no
hw.ramSize=2048
hw.sensors.orientation=yes
hw.touchScreen=yes
image.sysdir.1=system-images\android-36\default\x86_64\
showDeviceFrame=no
skin.dynamic=yes
skin.name=784x1640
skin.path=_no_skin
tag.id=default
target=android-36
vm.heapSize=256
"@ | Set-Content -Path "$base\home\avd\JiYin.avd\config.ini" -Encoding ascii
}
function Invoke-TestDevice {& "$base\sdk\platform-tools\adb.exe" -P 5043 -s emulator-5580 @args}
function Save-TestFrame([string]$name){
 & "$base\sdk\platform-tools\adb.exe" -P 5043 -s emulator-5580 exec-out screencap -p > "out\$name.png"
}
function Start-AndroidTest {
 & "$base\sdk\platform-tools\adb.exe" -P 5043 start-server
 $process=Start-Process -WindowStyle Hidden -FilePath "$base\sdk\emulator\emulator.exe" -WorkingDirectory "$base\sdk" -ArgumentList '-avd JiYin -port 5580 -no-window -no-snapshot -no-audio -no-boot-anim -no-metrics -gpu swiftshader -camera-back none -camera-front none -dns-server 223.5.5.5,119.29.29.29' -RedirectStandardOutput "$base\avd.log" -RedirectStandardError "$base\error.log" -PassThru
 "PID $($process.Id)"
 for($i=0;$i -lt 40;$i++){
  Start-Sleep -Seconds 3
  if((Invoke-TestDevice shell getprop sys.boot_completed 2>$null) -eq '1'){'Ready';return}
  if($process.HasExited){break}
 }
 Get-Content "$base\avd.log","$base\error.log" -Tail 12
}
