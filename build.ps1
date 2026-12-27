# Build helper: JDK22 + local Forge 1.20.1-47.4.28 SRG dev jars. No Gradle, no JDK17.
# ASCII only on purpose: this file is read by Windows PowerShell 5.1 (ANSI -> non-ASCII would break).
$ErrorActionPreference = 'Stop'

$root = $PSScriptRoot
$ver  = '1.18.1'
$name = "goety_finesse-$ver"

$JDK     = 'C:\Program Files\Java\jdk-22'
$javac   = Join-Path $JDK 'bin\javac.exe'
$jartool = Join-Path $JDK 'bin\jar.exe'

$L    = 'D:\MC\.minecraft\libraries'
$mods = 'D:\MC\.minecraft\versions\goety\mods'

$srg     = "$L\net\minecraft\client\1.20.1-20230612.114412\client-1.20.1-20230612.114412-srg.jar"
$forge   = "$L\net\minecraftforge\forge\1.20.1-47.4.28\forge-1.20.1-47.4.28-universal.jar"
$fmlcore = "$L\net\minecraftforge\fmlcore\1.20.1-47.4.28\fmlcore-1.20.1-47.4.28.jar"
$fmlloader  = "$L\net\minecraftforge\fmlloader\1.20.1-47.4.28\fmlloader-1.20.1-47.4.28.jar"
$javafml    = "$L\net\minecraftforge\javafmllanguage\1.20.1-47.4.28\javafmllanguage-1.20.1-47.4.28.jar"
$eventbus   = "$L\net\minecraftforge\eventbus\6.0.5\eventbus-6.0.5.jar"
$forgespi   = "$L\net\minecraftforge\forgespi\3.2.0\forgespi-3.2.0.jar"
$mixin   = "$L\org\spongepowered\mixin\0.8.5\mixin-0.8.5.jar"
$asm     = "$L\org\ow2\asm\asm\9.5\asm-9.5.jar;$L\org\ow2\asm\asm-tree\9.5\asm-tree-9.5.jar"
$netty   = "$L\io\netty\netty-buffer\4.1.82.Final\netty-buffer-4.1.82.Final.jar;$L\io\netty\netty-common\4.1.82.Final\netty-common-4.1.82.Final.jar;$L\io\netty\netty-transport\4.1.82.Final\netty-transport-4.1.82.Final.jar"
$lwjgl   = "$L\org\lwjgl\lwjgl\3.3.3\lwjgl-3.3.3.jar"
$glfw    = "$L\org\lwjgl\lwjgl-glfw\3.3.3\lwjgl-glfw-3.3.3.jar"
$slf4j   = "$L\org\slf4j\slf4j-api\2.0.17\slf4j-api-2.0.17.jar"
$gson    = "$L\com\google\code\gson\gson\2.10.1\gson-2.10.1.jar"
$guava   = "$L\com\google\guava\guava\32.1.2-jre\guava-32.1.2-jre.jar"
$lang3   = "$L\org\apache\commons\commons-lang3\3.14.0\commons-lang3-3.14.0.jar"
$log4j   = "$L\org\apache\logging\log4j\log4j-api\2.19.0\log4j-api-2.19.0.jar"
$brig    = "$L\com\mojang\brigadier\1.1.8\brigadier-1.1.8.jar"
$dfu     = "$L\com\mojang\datafixerupper\6.0.8\datafixerupper-6.0.8.jar"
$authlib = "$L\com\mojang\authlib\4.0.43\authlib-4.0.43.jar"
$fastutil= "$L\it\unimi\dsi\fastutil\8.5.12\fastutil-8.5.12.jar"
$nightcore = "$L\com\electronwill\night-config\core\3.6.4\core-3.6.4.jar"
$nighttoml = "$L\com\electronwill\night-config\toml\3.6.4\toml-3.6.4.jar"

$goety  = Get-ChildItem $mods -Filter '*goety-2.5.62*.jar' | Select-Object -First 1 -ExpandProperty FullName
$curios = Get-ChildItem $mods -Filter 'curios*.jar' | Select-Object -First 1 -ExpandProperty FullName
if (-not $goety) { throw 'Goety jar not found in mods dir' }

$cp = @($srg, $forge, $fmlcore, $fmlloader, $javafml, $eventbus, $forgespi, $mixin, $asm,
        $netty, $lwjgl, $glfw, $slf4j, $gson, $guava, $lang3, $log4j, $brig, $dfu,
        $authlib, $fastutil, $nightcore, $nighttoml, $goety, $curios) -join ';'

$classes = Join-Path $root 'build\classes'
$dist    = Join-Path $root 'dist'
Remove-Item -Recurse -Force $classes -ErrorAction SilentlyContinue
New-Item -ItemType Directory -Force -Path $classes, $dist | Out-Null

$sources = Get-ChildItem (Join-Path $root 'src\main\java') -Recurse -Filter '*.java' |
    Select-Object -ExpandProperty FullName
"sources: $($sources.Count)"

& $javac -proc:none --release 17 -encoding UTF-8 -nowarn -cp $cp -d $classes @sources
if ($LASTEXITCODE -ne 0) { throw "javac failed: $LASTEXITCODE" }

Copy-Item -Recurse -Force (Join-Path $root 'src\main\resources\*') $classes

$jarPath = Join-Path $dist "$name.jar"
Remove-Item -Force $jarPath -ErrorAction SilentlyContinue
& $jartool --create --file $jarPath --manifest (Join-Path $root 'packaging\MANIFEST.MF') -C $classes .
if ($LASTEXITCODE -ne 0) { throw "jar failed: $LASTEXITCODE" }

$item = Get-Item $jarPath
"built: $($item.FullName)  ($($item.Length) B)"
& $jartool --list --file $jarPath | Sort-Object
