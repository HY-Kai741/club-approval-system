package com.club.dao.jdbc;

import com.club.common.Db;
import com.club.dao.StatsDao;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class JdbcStatsDao implements StatsDao {
    @Override
    public Map<String, Object> overview(long userId, boolean student) {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("clubs", Db.count("SELECT COUNT(*) FROM club WHERE status = 1"));
        data.put("applications", Db.count("SELECT COUNT(*) FROM activity_application WHERE status <> 'DRAFT'"));
        data.put("approved", Db.count("SELECT COUNT(*) FROM activity_application WHERE status = 'APPROVED'"));
        data.put("pending", Db.count("SELECT COUNT(*) FROM activity_application "
                + "WHERE status IN ('PENDING_LEADER', 'PENDING_ADVISOR')"));
        data.put("activities", Db.count("SELECT COUNT(*) FROM activity_record"));
        data.put("notices", Db.count("SELECT COUNT(*) FROM notice WHERE status = 1"));
        data.put("myApplications", Db.count("SELECT COUNT(*) FROM activity_application WHERE applicant_id = ?", userId));
        data.put("myPending", Db.count("SELECT COUNT(*) FROM activity_application "
                + "WHERE applicant_id = ? AND status IN ('PENDING_LEADER', 'PENDING_ADVISOR')", userId));
        data.put("myApproved", Db.count("SELECT COUNT(*) FROM activity_application "
                + "WHERE applicant_id = ? AND status = 'APPROVED'", userId));
        data.put("leaderPending", Db.count("SELECT COUNT(*) FROM activity_application a "
                + "JOIN club c ON c.id = a.club_id WHERE c.leader_id = ? AND a.status = 'PENDING_LEADER'", userId));
        data.put("advisorPending", Db.count("SELECT COUNT(*) FROM activity_application a "
                + "JOIN club c ON c.id = a.club_id WHERE c.advisor_id = ? AND a.status = 'PENDING_ADVISOR'", userId));
        data.put("student", student);
        return data;
    }

    @Override
    public List<Map<String, Object>> byClub() {
        return Db.query("SELECT c.name AS club_name, COUNT(a.id) AS total, "
                        + "SUM(CASE WHEN a.status = 'APPROVED' THEN 1 ELSE 0 END) AS approved, "
                        + "SUM(CASE WHEN a.status = 'REJECTED' THEN 1 ELSE 0 END) AS rejected "
                        + "FROM club c LEFT JOIN activity_application a ON a.club_id = c.id "
                        + "AND a.status <> 'DRAFT' GROUP BY c.id, c.name ORDER BY total DESC, c.id",
                (rs, row) -> {
                    Map<String, Object> item = new LinkedHashMap<>();
                    item.put("clubName", rs.getString("club_name"));
                    item.put("total", rs.getLong("total"));
                    item.put("approved", rs.getLong("approved"));
                    item.put("rejected", rs.getLong("rejected"));
                    return item;
                });
    }

    @Override
    public List<Map<String, Object>> monthly(int year) {
        return Db.query("SELECT MONTH(created_at) AS month_no, COUNT(*) AS total, "
                        + "SUM(CASE WHEN status = 'APPROVED' THEN 1 ELSE 0 END) AS approved "
                        + "FROM activity_application WHERE YEAR(created_at) = ? AND status <> 'DRAFT' "
                        + "GROUP BY MONTH(created_at) ORDER BY month_no",
                (rs, row) -> {
                    Map<String, Object> item = new LinkedHashMap<>();
                    item.put("month", rs.getInt("month_no"));
                    item.put("total", rs.getLong("total"));
                    item.put("approved", rs.getLong("approved"));
                    return item;
                }, year);
    }

    @Override
    public Map<String, Object> approvalRate(String from, String to, Long clubId) {
        StringBuilder sql = new StringBuilder(
                "SELECT COUNT(*) AS total, "
                        + "SUM(CASE WHEN a.status = 'APPROVED' THEN 1 ELSE 0 END) AS approved, "
                        + "SUM(CASE WHEN a.status = 'REJECTED' THEN 1 ELSE 0 END) AS rejected "
                        + "FROM activity_application a WHERE a.status IN ('APPROVED', 'REJECTED') ");
        List<Object> params = new java.util.ArrayList<>();
        if (from != null && !from.isBlank()) {
            sql.append("AND a.created_at >= ? ");
            params.add(from + " 00:00:00");
        }
        if (to != null && !to.isBlank()) {
            sql.append("AND a.created_at <= ? ");
            params.add(to + " 23:59:59");
        }
        if (clubId != null && clubId > 0) {
            sql.append("AND a.club_id = ? ");
            params.add(clubId);
        }
        Map<String, Object> data = Db.queryOne(sql.toString(), (rs, row) -> {
            Map<String, Object> item = new LinkedHashMap<>();
            long total = rs.getLong("total");
            long approved = rs.getLong("approved");
            long rejected = rs.getLong("rejected");
            item.put("total", total);
            item.put("approved", approved);
            item.put("rejected", rejected);
            item.put("rate", total == 0 ? 0 : Math.round(approved * 1000.0 / total) / 10.0);
            return item;
        }, params.toArray());
        return data == null ? Map.of("total", 0, "approved", 0, "rejected", 0, "rate", 0) : data;
    }

    @Override
    public List<Map<String, Object>> latestNotices() {
        return Db.query("SELECT id, title, publish_time FROM notice WHERE status = 1 "
                        + "ORDER BY publish_time DESC LIMIT 4",
                (rs, row) -> {
                    Map<String, Object> item = new LinkedHashMap<>();
                    item.put("id", rs.getLong("id"));
                    item.put("title", rs.getString("title"));
                    item.put("publishTime", com.club.common.Dates.display(rs.getTimestamp("publish_time")));
                    return item;
                });
    }
}
