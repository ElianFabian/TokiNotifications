param(
	[Parameter(Mandatory)] [string] $AndroidSdk,
	[Parameter(Mandatory)] [string] $JavaHome,
	[Parameter(Mandatory)] [string] $DebugKeystore,
	[Parameter(Mandatory)] [string] $OutputDirectory
)

$ErrorActionPreference = 'Stop'
$PSNativeCommandUseErrorActionPreference = $true
$env:JAVA_HOME = $JavaHome
$tools = Join-Path $AndroidSdk 'build-tools/36.0.0'
$androidJar = Join-Path $AndroidSdk 'platforms/android-36/android.jar'
$manifest = Join-Path $PSScriptRoot 'AndroidManifest.xml'
$source = Join-Path $PSScriptRoot 'NotificationChurnService.java'
$keystore = (Resolve-Path -LiteralPath $DebugKeystore).Path
$output = (New-Item -ItemType Directory -Force -Path $OutputDirectory).FullName
$classes = (New-Item -ItemType Directory -Force -Path (Join-Path $output 'classes')).FullName

& (Join-Path $JavaHome 'bin/javac.exe') --release 8 -cp $androidJar -d $classes $source
$serviceClass = Join-Path $classes 'com/elianfabian/toki/benchmark/churn/NotificationChurnService.class'
& (Join-Path $tools 'd8.bat') --lib $androidJar --min-api 21 --output $output $serviceClass

Push-Location -LiteralPath $output
try {
	& (Join-Path $tools 'aapt.exe') package -f -M $manifest -I $androidJar -F 'unsigned.apk'
	& (Join-Path $tools 'aapt.exe') add 'unsigned.apk' 'classes.dex'
	& (Join-Path $tools 'zipalign.exe') -f 4 'unsigned.apk' 'aligned.apk'
	& (Join-Path $tools 'apksigner.bat') sign --ks $keystore --ks-key-alias androiddebugkey --ks-pass pass:android --key-pass pass:android --out 'notification-churn.apk' 'aligned.apk'
}
finally {
	Pop-Location
}
