@echo off
setlocal DisableDelayedExpansion
rem Download only the two pinned files into a new folder next to this script.
rem No game discovery, profile edits, elevation, or execution of downloaded code.
set "TWILIGHT_FOLDER=%~dp0"
"%SystemRoot%\System32\WindowsPowerShell\v1.0\powershell.exe" -NoProfile -NonInteractive -Command ^
  "$ErrorActionPreference='Stop';" ^
  "try {" ^
  " $out=Join-Path $env:TWILIGHT_FOLDER 'mods';" ^
  " if(Test-Path -LiteralPath $out){throw 'The mods folder already exists. Extract this update to a new empty folder first.'};" ^
  " $items=@(" ^
  "  @('curios-neoforge-9.5.1+1.21.1.jar','6529/130','a45df2125c26219974aba7507ffc9afe7b83acc941a386af3faacb1cc0056fde')," ^
  "  @('industrial-craft-2-nostalgia-21.1.0-local.37.jar','9365/653','56cf26e439383ec0efcb38d062a6c9617d8d80601bc1cbb70a35a8443accbc8f')" ^
  " );" ^
  " [Net.ServicePointManager]::SecurityProtocol=[Net.SecurityProtocolType]::Tls12;" ^
  " $web=New-Object System.Net.WebClient; $hash=[Security.Cryptography.SHA256]::Create(); $ready=@{};" ^
  " foreach($item in $items){" ^
  "  $name=$item[0]; Write-Host ('Downloading '+$name);" ^
  "  $data=$web.DownloadData(('https://edge.forgecdn.net/files/'+$item[1]+'/'+[uri]::EscapeDataString($name)));" ^
  "  if([BitConverter]::ToString($hash.ComputeHash($data)).Replace('-','') -ne $item[2]){throw ('SHA-256 mismatch for '+$name)};" ^
  "  $ready[$name]=$data;" ^
  " };" ^
  " $web.Dispose(); $hash.Dispose();" ^
  " $null=New-Item -ItemType Directory -Path $out;" ^
  " foreach($name in $ready.Keys){" ^
  "  $stream=[IO.File]::Open((Join-Path $out $name),[IO.FileMode]::CreateNew);" ^
  "  try{$stream.Write($ready[$name],0,$ready[$name].Length)}finally{$stream.Dispose()}" ^
  " };" ^
  " Write-Host ('Verified 2 of 2. Files are ready in '+$out);" ^
  " Write-Host 'Next: move old Curios 9.4.2 outside your game mods folder, then copy in both JARs.';" ^
  "}catch{Write-Host $_.Exception.Message; exit 1}"
set "RESULT=%ERRORLEVEL%"
if not "%RESULT%"=="0" echo Download stopped. See README-Twilight60.txt for manual download links.
if /i not "%~1"=="--batch" pause
exit /b %RESULT%
