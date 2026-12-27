@echo off
setlocal DisableDelayedExpansion
rem Only verify the bundled add-on and get Create from its official Modrinth CDN.
rem No profile discovery, changes to existing files or execution of downloaded code.
set "TWILIGHT_FOLDER=%~dp0"
"%SystemRoot%\System32\WindowsPowerShell\v1.0\powershell.exe" -NoProfile -NonInteractive -Command ^
  "$ErrorActionPreference='Stop';" ^
  "function Get-TwilightDigest([string]$name){$sha=[Security.Cryptography.SHA256]::Create();try{return [BitConverter]::ToString($sha.ComputeHash([IO.File]::ReadAllBytes($name))).Replace('-','')}finally{$sha.Dispose()}};" ^
  "try {" ^
  " $dir=Join-Path $env:TWILIGHT_FOLDER 'mods';" ^
  " if(!(Test-Path -LiteralPath $dir -PathType Container) -or ((Get-Item -LiteralPath $dir -Force).Attributes -band [IO.FileAttributes]::ReparsePoint)){throw 'Extract the full ZIP into a new folder first.'};" ^
  " $addon=Join-Path $dir 'twilight-rail-1.0.0-neoforge-1.21.1.jar';" ^
  " if((Get-TwilightDigest $addon) -ne '1230d628e2bb95d7aa22dc5c21b6d4878c177d939016f74f6b1b3a85d58a9311'){throw 'Twilight Rail hash mismatch. Extract a fresh copy.'};" ^
  " $file=Join-Path $dir 'create-1.21.1-6.0.10.jar';" ^
  " $expected='ef87fe5709f1ba1f5b8bb20a2925b5afb4669e178fd6d8bf10c167759eefe37a';" ^
  " if(!(Test-Path -LiteralPath $file)){" ^
  "  Write-Host 'Getting Create 6.0.10 from Modrinth...';" ^
  "  [Net.ServicePointManager]::SecurityProtocol=[Net.SecurityProtocolType]::Tls12;" ^
  "  $web=[System.Net.WebClient]::new(); $hash=[Security.Cryptography.SHA256]::Create();" ^
  "  try{" ^
  "   $web.Headers['User-Agent']='Twilight60/2.15.0 (github.com/riku8085-code/Twilight60)';" ^
  "   $data=$web.DownloadData('https://cdn.modrinth.com/data/LNytGWDc/versions/UjX6dr61/create-1.21.1-6.0.10.jar');" ^
  "   if([BitConverter]::ToString($hash.ComputeHash($data)).Replace('-','') -ne $expected){throw 'Create download hash mismatch.'};" ^
  "  }finally{$hash.Dispose();$web.Dispose()};" ^
  "  $out=[IO.File]::Open($file,[IO.FileMode]::CreateNew,[IO.FileAccess]::Write);" ^
  "  try{$out.Write($data,0,$data.Length)}finally{$out.Dispose()}" ^
  " };" ^
  " if((Get-TwilightDigest $file) -ne $expected){throw 'Unexpected Create file. Nothing was overwritten.'};" ^
  " Write-Host 'Verified 2 of 2. Copy both JARs from the extracted mods folder into your 56-mod profile.';" ^
  "}catch{Write-Host $_.Exception.Message; exit 1}"
set "RESULT=%ERRORLEVEL%"
if not "%RESULT%"=="0" echo See the manual download link in the instructions. Do not use unverified files.
if /i not "%~1"=="--batch" pause
exit /b %RESULT%
