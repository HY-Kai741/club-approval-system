package com.club.dao;

import com.club.domain.ApprovalRecord;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/**
 * 审批记录的数据访问契约。
 */
public interface ApprovalDaoInterface {
    void insert(Connection connection, long applicationId, long approverId,
                String stage, String decision, String comment) throws SQLException;

    List<ApprovalRecord> listByApplication(long applicationId);
}