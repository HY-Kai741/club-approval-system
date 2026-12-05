package com.club.util;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Properties;
import java.util.logging.Level;
import java.util.logging.Logger;

public final class Db {
    private static final Logger LOG = AppLog.get();
    private static String url;
    private static String username;
    private static String password;
    private static String driver;

    private Db() {
    }

    public static synchronized void init() {
        if (url != null) {
            return;
        }
        Properties properties = loadProperties();
        url = System.getenv().getOrDefault("CLUB_DB_URL",
                properties.getProperty("db.url", "").trim());
        username = System.getenv().getOrDefault("CLUB_DB_USER",
                properties.getProperty("db.user", "").trim());
        password = System.getenv().getOrDefault("CLUB_DB_PASSWORD",
                properties.getProperty("db.password", ""));
        driver = System.getenv().getOrDefault("CLUB_DB_DRIVER",
                properties.getProperty("db.driver", "com.mysql.cj.jdbc.Driver").trim());
        if (url.isBlank()) {
            throw new IllegalStateException("未配置数据库连接，请检查 src/main/resources/db.properties 或 CLUB_DB_URL");
        }
        if (url.startsWith("jdbc:h2:file:")) {
            String base = System.getProperty("catalina.base", System.getProperty("user.dir"));
            String dataDirectory = System.getenv().getOrDefault(
                    "APP_DATA_DIR", Path.of(base, "data", "club-approval").toString());
            try {
                Files.createDirectories(Path.of(dataDirectory));
            } catch (IOException exception) {
                throw new IllegalStateException("无法创建数据目录: " + dataDirectory, exception);
            }
        }
        try {
            Class.forName(driver);
            runResource("/db/schema.sql");
            if (count("SELECT COUNT(*) FROM sys_user") == 0) {
                runResource("/db/data.sql");
                LOG.info("演示数据初始化完成");
            }
            LOG.info(() -> "数据库已连接: " + url);
        } catch (Exception exception) {
            throw new IllegalStateException("数据库初始化失败", exception);
        }
    }

    public static Connection connect() throws SQLException {
        if (url == null) {
            init();
        }
        Connection connection = DriverManager.getConnection(url, username, password);
        connection.setAutoCommit(true);
        return connection;
    }

    public static <T> List<T> query(String sql, RowMapper<T> mapper, Object... params) {
        try (Connection connection = connect()) {
            return query(connection, sql, mapper, params);
        } catch (SQLException exception) {
            throw dbError(sql, exception);
        }
    }

    public static <T> List<T> query(Connection connection, String sql, RowMapper<T> mapper, Object... params)
            throws SQLException {
        long start = System.nanoTime();
        try (PreparedStatement statement = prepare(connection, sql, params);
             ResultSet resultSet = statement.executeQuery()) {
            List<T> rows = new ArrayList<>();
            int row = 1;
            while (resultSet.next()) {
                rows.add(mapper.map(resultSet, row++));
            }
            logSql(sql, params, rows.size(), start, null);
            return rows;
        } catch (SQLException exception) {
            logSql(sql, params, 0, start, exception);
            throw exception;
        }
    }

    public static <T> T queryOne(String sql, RowMapper<T> mapper, Object... params) {
        List<T> rows = query(sql, mapper, params);
        return rows.isEmpty() ? null : rows.get(0);
    }

    public static <T> T queryOne(Connection connection, String sql, RowMapper<T> mapper, Object... params)
            throws SQLException {
        List<T> rows = query(connection, sql, mapper, params);
        return rows.isEmpty() ? null : rows.get(0);
    }

    public static int update(String sql, Object... params) {
        try (Connection connection = connect()) {
            return update(connection, sql, params);
        } catch (SQLException exception) {
            throw dbError(sql, exception);
        }
    }

    public static int update(Connection connection, String sql, Object... params) throws SQLException {
        long start = System.nanoTime();
        try (PreparedStatement statement = prepare(connection, sql, params)) {
            int rows = statement.executeUpdate();
            logSql(sql, params, rows, start, null);
            return rows;
        } catch (SQLException exception) {
            logSql(sql, params, 0, start, exception);
            throw exception;
        }
    }

    public static long insert(String sql, Object... params) {
        try (Connection connection = connect()) {
            return insert(connection, sql, params);
        } catch (SQLException exception) {
            throw dbError(sql, exception);
        }
    }

    public static long insert(Connection connection, String sql, Object... params) throws SQLException {
        long start = System.nanoTime();
        try (PreparedStatement statement = prepare(connection, sql, params)) {
            int rows = statement.executeUpdate();
            long id = 0L;
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    id = keys.getLong(1);
                }
            }
            logSql(sql, params, rows, start, null);
            return id;
        } catch (SQLException exception) {
            logSql(sql, params, 0, start, exception);
            throw exception;
        }
    }

    public static long count(String sql, Object... params) {
        Long value = queryOne(sql, (resultSet, row) -> resultSet.getLong(1), params);
        return value == null ? 0L : value;
    }

    public static <T> T transaction(TxWork<T> work) {
        try (Connection connection = connect()) {
            connection.setAutoCommit(false);
            try {
                T result = work.run(connection);
                connection.commit();
                return result;
            } catch (Exception exception) {
                connection.rollback();
                if (exception instanceof ApiException apiException) {
                    throw apiException;
                }
                if (exception instanceof SQLException sqlException) {
                    throw dbError("事务执行", sqlException);
                }
                throw new IllegalStateException(exception);
            } finally {
                connection.setAutoCommit(true);
            }
        } catch (SQLException exception) {
            throw dbError("事务连接", exception);
        }
    }

    public static void runResource(String resource) {
        try (Connection connection = connect()) {
            String script;
            try (InputStream input = Db.class.getResourceAsStream(resource)) {
                if (input == null) {
                    throw new IllegalStateException("找不到 SQL 脚本: " + resource);
                }
                script = new String(input.readAllBytes(), StandardCharsets.UTF_8);
            }
            String cleaned = script.lines()
                    .filter(line -> !line.trim().startsWith("--"))
                    .reduce("", (left, right) -> left + right + "\n");
            try (Statement statement = connection.createStatement()) {
                for (String sql : cleaned.split(";")) {
                    String command = sql.trim();
                    if (!command.isEmpty()) {
                        statement.execute(command);
                    }
                }
            }
        } catch (Exception exception) {
            throw new IllegalStateException("执行 SQL 脚本失败: " + resource, exception);
        }
    }

    private static PreparedStatement prepare(Connection connection, String sql, Object... params) throws SQLException {
        PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
        for (int index = 0; index < params.length; index++) {
            statement.setObject(index + 1, params[index]);
        }
        return statement;
    }

    private static void logSql(String sql, Object[] params, int rows, long start, Exception error) {
        long cost = (System.nanoTime() - start) / 1_000_000;
        boolean sensitive = sql.toLowerCase(Locale.ROOT).contains("password");
        String arguments = sensitive ? "[hidden]" : Arrays.toString(params);
        if (error == null) {
            LOG.info(() -> "DB sql=" + compact(sql) + " params=" + arguments + " rows=" + rows + " cost=" + cost + "ms");
        } else {
            LOG.log(Level.SEVERE, "DB error sql=" + compact(sql) + " params=" + arguments
                    + " cost=" + cost + "ms reason=" + error.getMessage(), error);
        }
    }

    private static String compact(String sql) {
        return sql.replaceAll("\\s+", " ").trim();
    }

    private static Properties loadProperties() {
        Properties properties = new Properties();
        try (InputStream input = Db.class.getResourceAsStream("/db.properties")) {
            if (input != null) {
                properties.load(new java.io.InputStreamReader(input, StandardCharsets.UTF_8));
            }
        } catch (IOException exception) {
            throw new IllegalStateException("读取数据库配置失败", exception);
        }
        Path local = localConfigPath();
        if (local != null && Files.isRegularFile(local)) {
            try (var reader = Files.newBufferedReader(local, StandardCharsets.UTF_8)) {
                properties.load(reader);
            } catch (IOException exception) {
                throw new IllegalStateException("读取本地数据库配置失败: " + local, exception);
            }
        }
        return properties;
    }

    private static Path localConfigPath() {
        String explicit = System.getProperty("club.db.config");
        if (explicit != null && !explicit.isBlank()) {
            return Path.of(explicit);
        }
        String base = System.getProperty("catalina.base");
        return base == null || base.isBlank() ? null : Path.of(base, "conf", "club-approval.properties");
    }

    private static IllegalStateException dbError(String sql, SQLException exception) {
        return new IllegalStateException("数据库操作失败: " + compact(sql), exception);
    }

    @FunctionalInterface
    public interface RowMapper<T> {
        T map(ResultSet resultSet, int row) throws SQLException;
    }

    @FunctionalInterface
    public interface TxWork<T> {
        T run(Connection connection) throws Exception;
    }
}
