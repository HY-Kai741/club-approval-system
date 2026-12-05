package com.club.dao;

import java.sql.Connection;

/**
 * 事务边界契约，隔离业务层与具体 JDBC 事务实现。
 */
public interface TransactionManagerInterface {
    <T> T execute(TransactionWork<T> work);

    @FunctionalInterface
    interface TransactionWork<T> {
        T execute(Connection connection) throws Exception;
    }
}