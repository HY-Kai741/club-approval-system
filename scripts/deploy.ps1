param(
    [string]$TomcatHome = $env:CATALINA_HOME,
    [switch]$SkipBuild
)

$ErrorActionPreference = "Stop"
$projectRoot = Split-Path -Parent $PSScriptRoot

if (-not $TomcatHome) {
    $fallback = "E:\开发环境\TomCat\apache-tomcat-11.0.26"
    if (Test-Path -LiteralPath $fallback) {
        $TomcatHome = $fallback
    }
}
if (-not $TomcatHome -or -not (Test-Path -LiteralPath $TomcatHome)) {
    throw "未找到 Tomcat。请设置 CATALINA_HOME 或传入 -TomcatHome。"
}

Push-Location $projectRoot
try {
    if (-not $SkipBuild) {
        & "$projectRoot\scripts\build.ps1"
    }
    $war = Join-Path $projectRoot "target\club-approval.war"
    if (-not (Test-Path -LiteralPath $war)) {
        throw "WAR 不存在，请先构建。"
    }

    $env:CATALINA_HOME = $TomcatHome
    $shutdown = Join-Path $TomcatHome "bin\shutdown.bat"
    $startup = Join-Path $TomcatHome "bin\startup.bat"
    if (Test-Path -LiteralPath $shutdown) {
        & $shutdown 2>$null | Out-Null
        Start-Sleep -Seconds 4
    }

    Copy-Item -LiteralPath $war -Destination (Join-Path $TomcatHome "webapps\club-approval.war") -Force
    Start-Process -FilePath $startup -WorkingDirectory (Join-Path $TomcatHome "bin") -WindowStyle Hidden
    Start-Sleep -Seconds 7
    Write-Output "部署完成: http://localhost:8080/club-approval/login.html"
    Write-Output "Tomcat: $TomcatHome"
    Write-Output "日志: $TomcatHome\logs\club-approval\app-0.log"
} finally {
    Pop-Location
}
