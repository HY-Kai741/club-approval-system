package com.club.dao;

import com.club.util.Db;

public final class TransactionManager implements TransactionManagerInterface {
    @Override
    public <T> T execute(TransactionWork<T> work) {
        return Db.transaction(work::execute);
    }
}
