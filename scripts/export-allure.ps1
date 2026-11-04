param([string]$Adb)
$ErrorActionPreference = 'Stop'
$projectRoot = Split-Path $PSScriptRoot -Parent
if (-not $Adb) { $Adb = Join-Path "$env:LOCALAPPDATA\Android\Sdk" 'platform-tools\adb.exe' }
$destination = Join-Path $projectRoot ('build\report-export\' + [guid]::NewGuid().ToString())
New-Item -ItemType Directory -Path $destination -Force | Out-Null
$archive = Join-Path $destination 'allure-results.tar'
$processInfo = New-Object System.Diagnostics.ProcessStartInfo
$processInfo.FileName = $Adb
$processInfo.Arguments = 'exec-out run-as ru.edu.qamid tar -C files -cf - allure-results'
$processInfo.UseShellExecute = $false
$processInfo.RedirectStandardOutput = $true
$processInfo.RedirectStandardError = $true
$processInfo.CreateNoWindow = $true
$process = [System.Diagnostics.Process]::Start($processInfo)
$file = [System.IO.File]::Create($archive)
try { $process.StandardOutput.BaseStream.CopyTo($file) } finally { $file.Dispose() }
$process.WaitForExit()
if ($process.ExitCode -ne 0) { throw $process.StandardError.ReadToEnd() }
& tar.exe -xf $archive -C $destination
if ($LASTEXITCODE -ne 0) { throw 'Cannot unpack the device report' }
$results = Join-Path $destination 'allure-results'
if (-not (Get-ChildItem $results -Filter '*-result.json')) { throw 'No Allure results found' }
Compress-Archive -Path $results -DestinationPath (Join-Path $projectRoot 'allure-results.zip') -Force
Write-Host 'Report saved: allure-results.zip'
