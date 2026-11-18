param(
    [ValidateSet('Focused', 'Host', 'Release', 'Architecture', 'DeviceBuild', 'LockState')]
    [string]$Gate = 'Host',
    [string[]]$Tasks = @(),
    [switch]$Offline,
    [switch]$WriteLocks,
    [switch]$BootstrapVerification,
    [string]$EvidenceDirectory = 'output/tmp/verification',
    [int]$HeapMB = 0
)

$ErrorActionPreference = 'Stop'
$projectRoot = [IO.Path]::GetFullPath((Join-Path $PSScriptRoot '..'))
$evidence = [IO.Path]::GetFullPath((Join-Path $projectRoot $EvidenceDirectory))
if (-not $evidence.StartsWith($projectRoot + [IO.Path]::DirectorySeparatorChar, [StringComparison]::OrdinalIgnoreCase)) {
    throw 'EvidenceDirectory must stay inside the workspace.'
}
New-Item -ItemType Directory -Force -Path $evidence | Out-Null
# Native SQLite on Windows does not accept every long path supported by Java NIO.
$tempDirectory = Join-Path $projectRoot 'output/tmp/vt'
New-Item -ItemType Directory -Force -Path $tempDirectory | Out-Null
if ($Tasks.Count -eq 0) {
    $Tasks = switch ($Gate) {
        'Host' { @('assembleDebug', 'testDebugUnitTest', ':core:domain:test', ':core:model:test',
            ':core:testing:test', ':core:security:test', ':build-logic:convention:test',
            ':core:domain:jacocoTestReport', 'lintDebug', 'ktlintCheck') }
        'Release' { @('assembleRelease') }
        'Architecture' { @(':build-logic:convention:test') }
        'DeviceBuild' { @(':app:assembleDebugAndroidTest', ':app:assembleBenchmark', ':benchmark:assembleBenchmark') }
        'LockState' { @('resolveLockedClasspaths', ':build-logic:resolveLockedClasspaths') }
        'Focused' { throw 'Focused verification requires explicit -Tasks.' }
    }
}
if ($HeapMB -eq 0) { $HeapMB = if ($Gate -eq 'Release') { 1536 } else { 768 } }
$jvmTemp = $tempDirectory.Replace('\', '/')
$gradleArguments = @($Tasks) + @('--no-daemon', '--no-parallel', '--max-workers=1', '--continue',
    '-I', 'tools/low-memory-tests.init.gradle.kts', '-I', 'tools/verification-temp.init.gradle.kts',
    '-Pkotlin.compiler.execution.strategy=in-process',
    "-Dorg.gradle.jvmargs=-Xmx${HeapMB}m -XX:ActiveProcessorCount=2 -XX:+UseSerialGC -Dfile.encoding=UTF-8 -Djava.io.tmpdir=$jvmTemp")
if ($Offline) { $gradleArguments += '--offline' }
if ($Gate -eq 'LockState') {
    $gradleArguments += @('-I', 'tools/dependency-locks.init.gradle.kts', '--no-configuration-cache')
}
if (-not $BootstrapVerification) { $gradleArguments += @('--dependency-verification', 'strict') }
if ($WriteLocks) { $gradleArguments += @('--write-locks', '--no-configuration-cache') }
if ($BootstrapVerification) {
    $gradleArguments += @('--write-verification-metadata', 'sha256', '--no-configuration-cache')
}
$oldTemp = $env:TEMP
$oldTmp = $env:TMP
$exitCode = 1
$started = [DateTimeOffset]::UtcNow
Push-Location $projectRoot
try {
    $env:TEMP = $tempDirectory
    $env:TMP = $tempDirectory
    & ./gradlew.bat @gradleArguments *> (Join-Path $evidence "$Gate.log")
    $exitCode = $LASTEXITCODE
} finally {
    $env:TEMP = $oldTemp
    $env:TMP = $oldTmp
    Pop-Location
    [ordered]@{ Gate=$Gate; Tasks=$Tasks; ExitCode=$exitCode; StartedUtc=$started.ToString('o');
        FinishedUtc=[DateTimeOffset]::UtcNow.ToString('o'); HeapMB=$HeapMB;
        Offline=[bool]$Offline; WriteLocks=[bool]$WriteLocks;
        BootstrapVerification=[bool]$BootstrapVerification; Log="$Gate.log" } |
        ConvertTo-Json -Depth 4 | Set-Content (Join-Path $evidence "$Gate.json")
}
Get-Content (Join-Path $evidence "$Gate.log") -Tail 25
exit $exitCode
