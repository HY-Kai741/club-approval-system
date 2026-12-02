package com.club.dao;

import com.club.common.Dates;
import com.club.common.Db;
import com.club.model.Models.ApprovalRecord;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public class ApprovalDao {
    private static final Db.RowMapper<ApprovalRecord> MAPPER = (rs, row) -> new ApprovalRecord(
            rs.getLong("id"),
            rs.getLong("application_id"),
            rs.getLong("approver_id"),
            rs.getString("approver_name"),
            rs.getString("stage"),
            rs.getString("decision"),
            rs.getString("comment"),
            Dates.second(rs.getTimestamp("created_at"))
    );

    public void insert(Connection connection, long applicationId, long approverId,
                       String stage, String decision, String comment) throws SQLException {
        Db.insert(connection, "INSERT INTO approval_record "
                        + "(application_id, approver_id, stage, decision, comment) VALUES (?, ?, ?, ?, ?)",
                applicationId, approverId, stage, decision, comment);
    }

    public List<ApprovalRecord> listByApplication(long applicationId) {
        return Db.query("SELECT ar.id, ar.application_id, ar.approver_id, u.real_name AS approver_name, "
                        + "ar.stage, ar.decision, ar.comment, ar.created_at FROM approval_record ar "
                        + "JOIN sys_user u ON u.id = ar.approver_id WHERE ar.application_id = ? "
                        + "ORDER BY ar.created_at",
                MAPPER, applicationId);
    }

    public List<ApprovalRecord> recentByUser(long userId) {
        return Db.query("SELECT ar.id, ar.application_id, ar.approver_id, u.real_name AS approver_name, "
                        + "ar.stage, ar.decision, ar.comment, ar.created_at FROM approval_record ar "
                        + "JOIN sys_user u ON u.id = ar.approver_id WHERE ar.approver_id = ? "
                        + "ORDER BY ar.id DESC LIMIT 10", MAPPER, userId);
    }
}
