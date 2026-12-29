@echo off
setlocal DisableDelayedExpansion
rem Verify the two bundled JARs and fetch two fixed versions from Modrinth.
rem Only create missing files inside the extracted mods directory. Never run downloaded code.
set "TWILIGHT_FOLDER=%~dp0"
"%SystemRoot%\System32\WindowsPowerShell\v1.0\powershell.exe" -NoProfile -NonInteractive -Command ^
  "$ErrorActionPreference='Stop';" ^
  "function Get-TwilightDigest([byte[]]$bytes){$hash=[Security.Cryptography.SHA256]::Create();try{return [BitConverter]::ToString($hash.ComputeHash($bytes)).Replace('-','')}finally{$hash.Dispose()}};" ^
  "function Confirm-TwilightMod([string]$name,[string]$expected,[string]$url){" ^
  " $target=Join-Path $dir $name;" ^
  " if(!(Test-Path -LiteralPath $target)){" ^
  "  if(!$url){throw ('Missing bundled file. Extract the entire ZIP again. '+$name)};" ^
  "  Write-Host ('Downloading from Modrinth: '+$name);" ^
  "  $web=[System.Net.WebClient]::new();" ^
  "  try{$web.Headers['User-Agent']='Twilight60/2.16.0 (github.com/riku8085-code/Twilight60)';$data=$web.DownloadData($url)}finally{$web.Dispose()};" ^
  "  if((Get-TwilightDigest $data) -ne $expected){throw ('Modrinth download hash mismatch: '+$name)};" ^
  "  $out=[IO.File]::Open($target,[IO.FileMode]::CreateNew,[IO.FileAccess]::Write);" ^
  "  try{$out.Write($data,0,$data.Length)}finally{$out.Dispose()}" ^
  " };" ^
  " $info=Get-Item -LiteralPath $target -Force;" ^
  " if($info.PSIsContainer -or ($info.Attributes -band [IO.FileAttributes]::ReparsePoint) -or $info.Length -gt 8388608 -or (Get-TwilightDigest ([IO.File]::ReadAllBytes($target))) -ne $expected){throw ('Unexpected file. Nothing overwritten: '+$name)};" ^
  " Write-Host ('OK '+$name)" ^
  "};" ^
  "try{" ^
  " $dir=Join-Path $env:TWILIGHT_FOLDER 'mods';" ^
  " if(!(Test-Path -LiteralPath $dir -PathType Container) -or ((Get-Item -LiteralPath $dir -Force).Attributes -band [IO.FileAttributes]::ReparsePoint)){throw 'Extract the full ZIP into a new folder first.'};" ^
  " [Net.ServicePointManager]::SecurityProtocol=[Net.SecurityProtocolType]::Tls12;" ^
  " Confirm-TwilightMod 'twilightcqr-1.0.0-mc1.21.1.jar' '50e5689c10d5fc477e315fe2bab76ce4e36b845249f7326f99b0f26509301ad4' '';" ^
  " Confirm-TwilightMod 'twilight-flight-1.2.0-neoforge-1.21.1.jar' '2fa470fb7b88c87afc3dbfe87a094e6b555e739e8716fd6589b7933ab409ec98' '';" ^
  " Confirm-TwilightMod 'immersive_aircraft-neoforge-1.8.0+1.21.1.jar' '320ba8991dacfe5e0f67f191066f69b270f8a82ee3be69e15074bc3c4fe02a93' 'https://cdn.modrinth.com/data/x3HZvrj6/versions/UAcoOTV0/immersive_aircraft-neoforge-1.8.0%%2B1.21.1.jar';" ^
  " Confirm-TwilightMod 'man_of_many_planes-0.2.3+1.21.1-neoforge.jar' '1d38611a0830fef982dd1718e50a7b820329c1ab49e4dec1492a359758a2f622' 'https://cdn.modrinth.com/data/9qdTHi0q/versions/cQxBmeEC/man_of_many_planes-0.2.3%%2B1.21.1-neoforge.jar';" ^
  " Write-Host 'Verified 4 of 4. Remove ONLY twilightcqr-0.9.0-mc1.21.1.jar from the old profile, keep cqrepoured, then copy the 4 files.';" ^
  "}catch{Write-Host $_.Exception.Message;exit 1}"
set "RESULT=%ERRORLEVEL%"
if not "%RESULT%"=="0" echo See the manual download links in the instructions. Do not install unverified files.
if /i not "%~1"=="--batch" pause
exit /b %RESULT%
