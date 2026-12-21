$ErrorActionPreference="Stop"
Set-Location $PSScriptRoot
if(!$env:JAVA_HOME){$env:JAVA_HOME="C:\Program Files\Processing\app\resources\jdk"}
$env:Path="$env:JAVA_HOME\bin;$env:Path"
$bt="tools\android-15"
$android="tools\android-35\android.jar"
function Assert-ToolResult {if($LASTEXITCODE -ne 0){throw "Build failed ($LASTEXITCODE)"}}
$work="out\build"+[guid]::NewGuid().ToString("N").Substring(0,8)
New-Item -ItemType Directory -Path "$work\classes","$work\gen","$work\dex","private" -Force | Out-Null
& "$bt\aapt2.exe" compile --dir res -o "$work\res.zip"
Assert-ToolResult
& "$bt\aapt2.exe" link --manifest AndroidManifest.xml -I $android -A assets --java "$work\gen" -o "$work\base.apk" "$work\res.zip"
Assert-ToolResult
$src=(Get-ChildItem src,"$work\gen" -Recurse -Filter *.java).FullName
javac -encoding UTF-8 -source 8 -target 8 -bootclasspath "$android;$bt\core-lambda-stubs.jar" -d "$work\classes" $src
Assert-ToolResult
jar cf "$work\app.jar" -C "$work\classes" .
Assert-ToolResult
java -cp "$bt\lib\d8.jar" com.android.tools.r8.D8 --release --lib $android --min-api 28 --output "$work\dex" "$work\app.jar"
Assert-ToolResult
Add-Type -AssemblyName System.IO.Compression.FileSystem
$zip=[System.IO.Compression.ZipFile]::Open((Resolve-Path "$work\base.apk"),"Update")
try{[System.IO.Compression.ZipFileExtensions]::CreateEntryFromFile($zip,(Resolve-Path "$work\dex\classes.dex"),"classes.dex") | Out-Null}finally{$zip.Dispose()}
& "$bt\zipalign.exe" -P 16 -f 4 "$work\base.apk" "$work\aligned.apk"
Assert-ToolResult
if(!(Test-Path private\release.jks)){
 $password=[guid]::NewGuid().ToString("N")+[guid]::NewGuid().ToString("N")
 [System.IO.File]::WriteAllText("$PSScriptRoot\private\password",$password)
 keytool -genkeypair -keystore private\release.jks -storepass:file private\password -keypass:file private\password -alias jiyin -keyalg RSA -keysize 3072 -validity 10000 -dname "CN=JiYin Personal"
 Assert-ToolResult
}
java -jar "$bt\lib\apksigner.jar" sign --ks private\release.jks --ks-pass file:private\password --v4-signing-enabled false --out JiYin-1.4.apk "$work\aligned.apk"
Assert-ToolResult
java -jar "$bt\lib\apksigner.jar" verify --verbose --print-certs JiYin-1.4.apk
Assert-ToolResult
& "$bt\zipalign.exe" -c -P 16 4 JiYin-1.4.apk
Assert-ToolResult
Get-FileHash JiYin-1.4.apk
