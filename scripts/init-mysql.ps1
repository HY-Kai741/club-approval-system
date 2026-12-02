param(
    [string]$AdminUser = "root",
    [string]$AdminPasswordFile = "",
    [string]$MySql = "mysql"
)

$ErrorActionPreference = "Stop"
$projectRoot = Split-Path -Parent $PSScriptRoot
if (-not (Get-Command $MySql -ErrorAction SilentlyContinue)) {
    throw "未找到 mysql 客户端。请把 MySQL bin 目录加入 PATH，或使用 -MySql 指定 mysql.exe 路径。"
}

if ($AdminPasswordFile) {
    if (-not (Test-Path -LiteralPath $AdminPasswordFile)) {
        throw "密码文件不存在: $AdminPasswordFile"
    }
    $adminPassword = (Get-Content -LiteralPath $AdminPasswordFile -Raw -Encoding UTF8).Trim()
} else {
    $secure = Read-Host "请输入 MySQL 管理员密码" -AsSecureString
    $pointer = [Runtime.InteropServices.Marshal]::SecureStringToBSTR($secure)
    try {
        $adminPassword = [Runtime.InteropServices.Marshal]::PtrToStringBSTR($pointer)
    } finally {
        [Runtime.InteropServices.Marshal]::ZeroFreeBSTR($pointer)
    }
}

$env:MYSQL_PWD = $adminPassword
try {
    Write-Output "[1/3] 创建数据库和应用账号..."
    Get-Content -LiteralPath (Join-Path $projectRoot "db\00_create_database.sql") -Raw -Encoding UTF8 |
        & $MySql -u $AdminUser --default-character-set=utf8mb4
    if ($LASTEXITCODE -ne 0) { throw "创建数据库失败" }

    $env:MYSQL_PWD = "REDACTED_DB_PASSWORD"
    Write-Output "[2/3] 创建 13 张表..."
    Get-Content -LiteralPath (Join-Path $projectRoot "db\01_schema.sql") -Raw -Encoding UTF8 |
        & $MySql -u club_approval_app --default-character-set=utf8mb4 club_approval
    if ($LASTEXITCODE -ne 0) { throw "建表失败" }

    Write-Output "[3/3] 导入演示数据..."
    Get-Content -LiteralPath (Join-Path $projectRoot "db\02_seed.sql") -Raw -Encoding UTF8 |
        & $MySql -u club_approval_app --default-character-set=utf8mb4 club_approval
    if ($LASTEXITCODE -ne 0) { throw "导入演示数据失败" }

    Write-Output "MySQL 初始化完成。数据库: club_approval，共 13 张表。"
} finally {
    Remove-Item Env:MYSQL_PWD -ErrorAction SilentlyContinue
}
