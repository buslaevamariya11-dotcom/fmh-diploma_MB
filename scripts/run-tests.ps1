param([string]$Login, [Security.SecureString]$Password)
$ErrorActionPreference = 'Stop'
$projectRoot = Split-Path $PSScriptRoot -Parent
if (-not $env:JAVA_HOME) { $env:JAVA_HOME = 'C:\Program Files\Android\Android Studio\jbr' }
if (-not $env:ANDROID_HOME) { $env:ANDROID_HOME = "$env:LOCALAPPDATA\Android\Sdk" }
$adb = Join-Path $env:ANDROID_HOME 'platform-tools\adb.exe'
$devices = @(& $adb devices | Select-String '^\S+\s+device$')
if ($devices.Count -ne 1) { throw 'Start exactly one Android API 36 device before running tests' }
$api = (& $adb shell getprop ro.build.version.sdk).Trim()
if ($api -ne '36') { throw "Expected API 36, found $api" }
if (-not $Login) { $Login = Read-Host 'Training login' }
if (-not $Password) { $Password = Read-Host 'Training password' -AsSecureString }
$pointer = [Runtime.InteropServices.Marshal]::SecureStringToBSTR($Password)
Push-Location $projectRoot
try {
    $plainPassword = [Runtime.InteropServices.Marshal]::PtrToStringBSTR($pointer)
    & .\gradlew.bat :app:assembleDebug :app:assembleDebugAndroidTest --console=plain
    if ($LASTEXITCODE -ne 0) { throw 'APK build failed' }
    & $adb install -r 'app\build\outputs\apk\debug\app-debug.apk'
    if ($LASTEXITCODE -ne 0) { throw 'Cannot install application. Remove an APK signed by another developer key from this test emulator, then retry.' }
    & $adb install -r 'app\build\outputs\apk\androidTest\debug\app-debug-androidTest.apk'
    if ($LASTEXITCODE -ne 0) { throw 'Cannot install test APK' }
    & $adb shell cmd locale set-app-locales ru.edu.qamid --user 0 --locales ru-RU
    & $adb shell run-as ru.edu.qamid rm -rf /data/user/0/ru.edu.qamid/files/allure-results
    $testOutput = New-Object System.Collections.Generic.List[string]
    & $adb shell am instrument -w -r -e package ru.edu.qamid.automation -e notClass ru.edu.qamid.automation.ProcessCrashTest -e login $Login -e password $plainPassword ru.edu.qamid.test/io.qameta.allure.android.runners.AllureAndroidJUnitRunner | ForEach-Object { $testOutput.Add([string]$_); Write-Host $_ }
    $crashFailed = & "$PSScriptRoot\run-crash-regression.ps1" -Adb $adb -Login $Login -Password $plainPassword
    & "$PSScriptRoot\export-allure.ps1" -Adb $adb
    if ($crashFailed -or ($testOutput -match "FAILURES!!!|INSTRUMENTATION_FAILED|shortMsg=")) { throw "Tests reported failures. Inspect allure-results.zip, including linked defects." }
} finally {
    $plainPassword = $null
    [Runtime.InteropServices.Marshal]::ZeroFreeBSTR($pointer)
    Pop-Location
}
