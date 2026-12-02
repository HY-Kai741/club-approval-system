$ErrorActionPreference = "Stop"
$projectRoot = Split-Path -Parent $PSScriptRoot
Push-Location $projectRoot
try {
    mvn clean package
    if ($LASTEXITCODE -ne 0) {
        throw "Maven 构建失败"
    }
    Write-Output "构建成功: $projectRoot\target\club-approval.war"
} finally {
    Pop-Location
}
