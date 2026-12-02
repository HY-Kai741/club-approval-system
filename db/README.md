# MySQL 初始化说明

本项目数据库名为 `club_approval`，应用账号为 `club_approval_app`。应用启动时会执行 `01_schema.sql` 并在空库时导入 `02_seed.sql`，也可以按下面步骤手动一次导入。

## 1. 创建数据库与应用账号

在项目根目录执行，命令会提示输入本机 MySQL 管理员密码：

```powershell
mysql -uroot -p --default-character-set=utf8mb4 -e "source db/00_create_database.sql"
```

## 2. 建表与导入演示数据

```powershell
mysql -uclub_approval_app -pREDACTED_DB_PASSWORD --default-character-set=utf8mb4 club_approval -e "source db/01_schema.sql"
mysql -uclub_approval_app -pREDACTED_DB_PASSWORD --default-character-set=utf8mb4 club_approval -e "source db/02_seed.sql"
```

## 3. 检查结果

```powershell
mysql -uclub_approval_app -pREDACTED_DB_PASSWORD --default-character-set=utf8mb4 club_approval -e "SHOW TABLES; SELECT COUNT(*) AS users FROM sys_user;"
```

应看到 13 张表，用户数为 8。

## 账号说明

应用连接配置位于 `src/main/resources/db.properties`，仅使用受限的 `club_approval_app` 账号。MySQL root 密码不写入项目文件。

如学校机房的账号命名规则不同，只需修改 `00_create_database.sql` 和 `db.properties` 中的账号，并同步修改 Grant 语句。
