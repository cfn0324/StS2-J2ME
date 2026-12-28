$ErrorActionPreference = 'Stop'
$localEmulator = Join-Path $PSScriptRoot 'tools\emulator'
$kemuPath = if ($env:KEMU_HOME) { $env:KEMU_HOME } elseif (Test-Path (Join-Path $localEmulator 'KEmulator.jar')) { $localEmulator } else { Join-Path $env:USERPROFILE 'Desktop\kemnnx64.v2.21.4\kemnnx64' }
$javaPath = if ($env:JRE8_HOME) { Join-Path $env:JRE8_HOME 'bin\javaw.exe' } else { 'D:\java\jre8\bin\javaw.exe' }
$launchArgs = @(
    "-Djava.library.path=$kemuPath", '-Xmx256M', '-Dfile.encoding=UTF-8',
    '-jar', (Join-Path $kemuPath 'KEmulator.jar'), '-jar', 'StS2.jar', '-screen', '320x240'
)
Push-Location $PSScriptRoot
try { & $javaPath @launchArgs } finally { Pop-Location }
