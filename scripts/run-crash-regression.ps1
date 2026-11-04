param(
    [Parameter(Mandatory=$true)][string]$Adb,
    [Parameter(Mandatory=$true)][string]$Login,
    [Parameter(Mandatory=$true)][string]$Password
)
$ErrorActionPreference = 'Stop'
$projectRoot = Split-Path $PSScriptRoot -Parent
$scratch = Join-Path $projectRoot ('build\crash-monitor\' + [guid]::NewGuid().ToString())
New-Item -ItemType Directory -Path $scratch -Force | Out-Null
$start = [DateTimeOffset]::UtcNow.ToUnixTimeMilliseconds()
$output = @(& $Adb shell am instrument -w -r -e class ru.edu.qamid.automation.ProcessCrashTest -e login $Login -e password $Password ru.edu.qamid.test/io.qameta.allure.android.runners.AllureAndroidJUnitRunner)
$stop = [DateTimeOffset]::UtcNow.ToUnixTimeMilliseconds()
$output | Write-Host
if ($output -match 'shortMsg=Process crashed') {
    # The instrumented app and its runner share a process. A real process crash
    # prevents the in-process Allure listener from writing its final result.
    # Preserve the actual invocation outcome rather than losing this test.
    $id = [guid]::NewGuid().ToString()
    $logName = "$id-crash.log"
    $runtimeName = "$id-runtime.log"
    $imageName = "$id-screen.png"
    $jsonName = "$id-result.json"
    $utf8 = New-Object System.Text.UTF8Encoding($false)
    [IO.File]::WriteAllText((Join-Path $scratch $logName), ($output -join "`n"), $utf8)
    # Read only fatal runtime entries from this invocation, excluding HTTP logs.
    $runtime = @(& $Adb logcat -d -v epoch -s AndroidRuntime:E) | Where-Object {
        $_ -match '^\s*(\d+\.\d+)' -and [double]$Matches[1] -ge ($start / 1000.0 - 1)
    }
    [IO.File]::WriteAllText((Join-Path $scratch $runtimeName), ($runtime -join "`n"), $utf8)
    $info = New-Object System.Diagnostics.ProcessStartInfo
    $info.FileName = $Adb
    $info.Arguments = 'exec-out screencap -p'
    $info.UseShellExecute = $false
    $info.RedirectStandardOutput = $true
    $info.CreateNoWindow = $true
    $capture = [Diagnostics.Process]::Start($info)
    $image = [IO.File]::Create((Join-Path $scratch $imageName))
    try { $capture.StandardOutput.BaseStream.CopyTo($image) } finally { $image.Dispose() }
    $capture.WaitForExit()
    $trace = ($output -join "`n") + "`n" + ($runtime -join "`n")
    $knownBug = $trace -match 'User must be authorized'
    $links = @()
    if ($knownBug) { $links += @{name='BUG-002'; type='issue'; url='https://github.com/buslaevamariya11-dotcom/fmh-diploma_MB/issues/2'} }
    $result = @{
        uuid=$id
        historyId='ru.edu.qamid.automation.ProcessCrashTest.logoutRemainsUnauthorizedAfterRecreation'
        name='TC-007: logout regression - application process crashed'
        fullName='ru.edu.qamid.automation.ProcessCrashTest.logoutRemainsUnauthorizedAfterRecreation'
        status='broken'
        stage='finished'
        start=$start
        stop=$stop
        description='Recorded by the external process monitor from the actual instrumentation output. The app process died before its in-process Allure listener could finalize the test. See the attached unmodified runner output and post-crash screen.'
        statusDetails=@{message='Instrumented application process crashed'; trace=$trace}
        labels=@(@{name='epic';value='Mobile hospice'},@{name='feature';value='Logout crash regression'},@{name='suite';value='ProcessCrashTest'},@{name='framework';value='JUnit4 + external crash monitor'})
        links=$links
        attachments=@(@{name='Actual instrumentation output';source=$logName;type='text/plain'},@{name='Fatal runtime entries from this invocation';source=$runtimeName;type='text/plain'},@{name='Screen after process crash';source=$imageName;type='image/png'})
        steps=@(@{name='Execute isolated logout regression and observe process termination';status='broken';stage='finished';start=$start;stop=$stop})
    }
    # Prefer a native result if the in-process listener managed to finalize it.
    # This prevents double counting the same test after an asynchronous crash.
    $nativeNames = @(& $Adb shell run-as ru.edu.qamid sh -c "'grep -l ProcessCrashTest files/allure-results/*-result.json'")
    foreach ($nativeName in $nativeNames) {
        if ($nativeName -notmatch '^files/allure-results/[a-zA-Z0-9-]+-result\.json$') { continue }
        $nativeText = (& $Adb exec-out run-as ru.edu.qamid cat $nativeName) -join "`n"
        try { $nativeResult = $nativeText | ConvertFrom-Json }
        catch {
            # Keep a crash-interrupted native write as diagnostic evidence,
            # rather than exposing malformed JSON to the Allure importer.
            $fragmentName = (Split-Path $nativeName -Leaf) + '.partial.txt'
            & $Adb shell run-as ru.edu.qamid mv $nativeName "files/allure-results/$fragmentName"
            if ($LASTEXITCODE -ne 0) { throw 'Cannot preserve incomplete native crash result' }
            $result.attachments += @{name='Incomplete native listener output';source=$fragmentName;type='text/plain'}
            continue
        }
        if ($nativeResult.fullName -eq $result.fullName) {
            $nativeResult.attachments = @($nativeResult.attachments) + $result.attachments
            $nativeResult.description = $result.description
            # Even if the test listener finalized just before the asynchronous
            # crash, the invocation itself did not finish successfully.
            $nativeResult.status = 'broken'
            $nativeResult.stage = 'finished'
            $nativeResult | Add-Member -NotePropertyName statusDetails -NotePropertyValue $result.statusDetails -Force
            $nativeResult.steps = @($nativeResult.steps) + $result.steps
            $nativeResult.links = @($nativeResult.links) + $result.links
            $result = $nativeResult
            $jsonName = Split-Path $nativeName -Leaf
            break
        }
    }
    [IO.File]::WriteAllText((Join-Path $scratch $jsonName), ($result | ConvertTo-Json -Depth 10), $utf8)
    & $Adb shell run-as ru.edu.qamid mkdir -p files/allure-results
    foreach ($name in @($logName,$runtimeName,$imageName,$jsonName)) {
        $temporary = "/data/local/tmp/diploma-$name"
        try {
            & $Adb push (Join-Path $scratch $name) $temporary | Out-Null
            if ($LASTEXITCODE -ne 0) { throw "Cannot stage crash-monitor attachment: $name" }
            & $Adb shell chmod 644 $temporary
            & $Adb shell run-as ru.edu.qamid cp $temporary "files/allure-results/$name"
            if ($LASTEXITCODE -ne 0) { throw "Cannot save crash-monitor attachment: $name" }
        } finally {
            & $Adb shell rm -f $temporary
        }
        $expectedSize = (Get-Item -LiteralPath (Join-Path $scratch $name)).Length
        $actualSize = (& $Adb shell run-as ru.edu.qamid stat -c %s "files/allure-results/$name").Trim()
        if ([long]$actualSize -ne $expectedSize) { throw "Incomplete crash-monitor transfer: $name" }
    }
    Write-Host 'External monitor recorded a real application process crash in Allure.'
    return $true
}
elseif ($output -match 'FAILURES!!!|INSTRUMENTATION_FAILED|shortMsg=') {
    Write-Host 'The isolated regression reported a failure; inspect its native Allure result.'
    return $true
}

return $false
