param(
    [ValidateSet("run", "test", "package")]
    [string]$Mode = "run",
    [string]$Profile = "",
    [switch]$Offline
)

$ScriptPath = $MyInvocation.MyCommand.Path
$ProjectDir = if ($ScriptPath) { Split-Path -Parent $ScriptPath } else { (Get-Location).Path }

$MvnArgs = @()
if ($Offline) { $MvnArgs += "-o" }
$MvnArgs += @("-f", "$ProjectDir\pom.xml")

switch ($Mode) {
    "test"    { $MvnArgs += "test" }
    "package" { $MvnArgs += "package" }
    default   {
        $MvnArgs += "spring-boot:run"
        if ($Profile) { $MvnArgs += "-Dspring-boot.run.profiles=$Profile" }
    }
}

# 1) 팀원 PC에 Maven(mvn)이 설치되어 있으면 우선 사용
$SysMvn = Get-Command mvn -ErrorAction SilentlyContinue
if ($SysMvn) {
    & mvn @MvnArgs
    exit $LASTEXITCODE
}

# 2) 로컬 Maven Wrapper 캐시 사용 (한글 경로 안전 실행)
$MavenHome = Get-ChildItem "$env:USERPROFILE\.m2\wrapper\dists\apache-maven-3.9*" -Recurse -Directory -Filter "bin" -ErrorAction SilentlyContinue |
    Select-Object -First 1 | ForEach-Object { $_.Parent.FullName }

if (-not $MavenHome) {
    $MavenHome = Get-ChildItem "$env:USERPROFILE\.m2\wrapper\dists\apache-maven-*" -Recurse -Directory -Filter "bin" -ErrorAction SilentlyContinue |
        Select-Object -First 1 | ForEach-Object { $_.Parent.FullName }
}

if (-not $MavenHome) {
    Write-Error "Maven을 찾을 수 없습니다. Eclipse/STS(또는 IntelliJ)에서 Existing Maven Project로 열어 SamcheokEvApplication.java를 실행해 주세요."
    exit 1
}

$BootJar = Get-ChildItem "$MavenHome\boot\plexus-classworlds-*.jar" | Select-Object -First 1 -ExpandProperty FullName
$JavaArgs = @(
    "-classpath", $BootJar,
    "-Dclassworlds.conf=$MavenHome\bin\m2.conf",
    "-Dmaven.home=$MavenHome",
    "-Dmaven.multiModuleProjectDirectory=$ProjectDir",
    "org.codehaus.plexus.classworlds.launcher.Launcher"
) + $MvnArgs

& java @JavaArgs
exit $LASTEXITCODE
