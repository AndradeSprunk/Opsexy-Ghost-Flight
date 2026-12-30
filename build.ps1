param(
    $Prism="$env:APPDATA\PrismLauncher",
    $JavaHome="C:\Program Files\Java\jdk-25.0.5.0.3",
    $MeteorInstance="br",
    $Original="$Prism\instances\opsexy-1.21.11\minecraft\mods\opsexy-fabric-1.0-1.21.11.jar"
)
$ErrorActionPreference="Stop"
$mc="$Prism\instances\$MeteorInstance\minecraft"
$client=(Get-ChildItem "$mc\.fabric\remappedJars\minecraft-1.21.11-*\client-intermediary.jar" | Select-Object -First 1).FullName
$libs=(Get-ChildItem "$Prism\libraries" -Recurse -Filter *.jar | Where-Object Name -NotMatch '^minecraft-.*-client.jar').FullName -join ';'
$via=(Get-ChildItem "$mc\.fabric\processedMods\com_viaversion_viaversion-common*.jar" | Select-Object -First 1).FullName
$orbit=(Get-ChildItem "$mc\.fabric\processedMods\meteordevelopment_orbit*.jar" | Select-Object -First 1).FullName
$cp="$client;$mc\mods\meteor-client-1.21.11-86.jar;$mc\mods\ViaFabricPlus-4.4.15.jar;$via;$orbit;$libs"
$build=Join-Path $PSScriptRoot ("build\"+[guid]::NewGuid().ToString("N").Substring(0,8))
$classes="$build\classes"
New-Item $classes -ItemType Directory -Force | Out-Null
$javac="$JavaHome\bin\javac.exe"
& $javac --release 21 -proc:none -cp $libs -d $build "$PSScriptRoot\Port.java"
if ($LASTEXITCODE) {throw 'Port.java'}
& "$JavaHome\bin\java.exe" -cp "$build;$libs" Port $Original $classes
if ($LASTEXITCODE) {throw 'Original incompatível'}
$src=(Get-ChildItem "$PSScriptRoot\src" -Recurse -Filter *.java).FullName
& $javac --release 21 -encoding UTF-8 -proc:none -cp "$classes;$cp" -d $classes $src
if ($LASTEXITCODE) {throw 'Erro ao compilar'}
Copy-Item "$PSScriptRoot\resources\*" $classes
& "$JavaHome\bin\jar.exe" --create --file "$PSScriptRoot\Opsexy-Ghost-Flight-1.21.11.jar" -C $classes .
if ($LASTEXITCODE) {throw 'Erro ao empacotar'}
Write-Output $classes
