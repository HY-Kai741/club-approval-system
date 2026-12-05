package com.club.dao;

import com.club.util.Dates;
import com.club.util.Db;
import com.club.domain.Application;
import com.club.domain.ApplicationLock;
import com.club.query.ApplicationQuery;
import com.club.query.Pagination;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ApplicationDao implements ApplicationDaoInterface {
    private static final String SELECT = "SELECT a.id, a.application_no, a.title, a.club_id, "
            + "c.name AS club_name, a.type_id, t.type_name, a.applicant_id, u.real_name AS applicant_name, "
            + "a.location, a.start_time, a.end_time, a.expected_people, a.budget, a.content, a.status, "
            + "a.submitted_at, a.created_at, a.updated_at "
            + "FROM activity_application a JOIN club c ON c.id = a.club_id "
            + "JOIN activity_type t ON t.id = a.type_id "
            + "JOIN sys_user u ON u.id = a.applicant_id ";

    private static final Db.RowMapper<Application> MAPPER = (rs, row) -> new Application(
            rs.getLong("id"),
            rs.getString("application_no"),
            rs.getString("title"),
            rs.getLong("club_id"),
            rs.getString("club_name"),
            rs.getLong("type_id"),
            rs.getString("type_name"),
            rs.getLong("applicant_id"),
            rs.getString("applicant_name"),
            rs.getString("location"),
            Dates.display(rs.getTimestamp("start_time")),
            Dates.display(rs.getTimestamp("end_time")),
            rs.getInt("expected_people"),
            rs.getBigDecimal("budget"),
            rs.getString("content"),
            rs.getString("status"),
            Dates.display(rs.getTimestamp("submitted_at")),
            Dates.second(rs.getTimestamp("created_at")),
            Dates.second(rs.getTimestamp("updated_at"))
    );

    @Override
    public List<Application> findPage(Connection connection, long userId, boolean all,
                                      ApplicationQuery query, Pagination page) throws SQLException {
        StringBuilder sql = new StringBuilder(SELECT + "WHERE 1 = 1 ");
        List<Object> params = new ArrayList<>();
        appendFilters(sql, params, userId, all, query);
        sql.append("ORDER BY a.id DESC LIMIT ? OFFSET ?");
        params.add(page.pageSize());
        params.add(page.getOffset());
        return Db.query(connection, sql.toString(), MAPPER, params.toArray());
    }

    @Override
    public long count(Connection connection, long userId, boolean all, ApplicationQuery query)
            throws SQLException {
        StringBuilder sql = new StringBuilder(
                "SELECT COUNT(*) FROM activity_application a WHERE 1 = 1 ");
        List<Object> params = new ArrayList<>();
        appendFilters(sql, params, userId, all, query);
        Long total = Db.queryOne(connection, sql.toString(),
                (rs, row) -> rs.getLong(1), params.toArray());
        return total == null ? 0L : total;
    }

    @Override
    public Application find(long id) {
        return Db.queryOne(SELECT + "WHERE a.id = ?", MAPPER, id);
    }

    @Override
    public Application find(Connection connection, long id) throws SQLException {
        return Db.queryOne(connection, SELECT + "WHERE a.id = ?", MAPPER, id);
    }

    @Override
    public ApplicationLock lock(Connection connection, long id) throws SQLException {
        return Db.queryOne(connection,
                "SELECT id, applicant_id, club_id, status FROM activity_application WHERE id = ?",
                (rs, row) -> new ApplicationLock(rs.getLong("id"), rs.getLong("applicant_id"),
                        rs.getLong("club_id"), rs.getString("status")), id);
    }

    @Override
    public long insert(String no, String title, long clubId, long typeId, long applicantId,
                       String location, String startTime, String endTime, int expectedPeople,
                       BigDecimal budget, String content, String status) {
        return Db.insert("INSERT INTO activity_application "
                        + "(application_no, title, club_id, type_id, applicant_id, location, "
                        + "start_time, end_time, expected_people, budget, content, status) "
                        + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
                no, title, clubId, typeId, applicantId, location,
                Dates.parse(startTime), Dates.parse(endTime), expectedPeople, budget, content, status);
    }

    @Override
    public int update(long id, String title, long clubId, long typeId, String location,
                      String startTime, String endTime, int expectedPeople,
                      BigDecimal budget, String content) {
        return Db.update("UPDATE activity_application SET title = ?, club_id = ?, type_id = ?, "
                        + "location = ?, start_time = ?, end_time = ?, expected_people = ?, budget = ?, "
                        + "content = ?, updated_at = CURRENT_TIMESTAMP WHERE id = ?",
                title, clubId, typeId, location, Dates.parse(startTime), Dates.parse(endTime),
                expectedPeople, budget, content, id);
    }

    @Override
    public int updateStatus(long id, String status, boolean stampSubmitted) {
        if (stampSubmitted) {
            return Db.update("UPDATE activity_application SET status = ?, submitted_at = CURRENT_TIMESTAMP, "
                    + "updated_at = CURRENT_TIMESTAMP WHERE id = ?", status, id);
        }
        return Db.update("UPDATE activity_application SET status = ?, updated_at = CURRENT_TIMESTAMP "
                + "WHERE id = ?", status, id);
    }

    @Override
    public int updateStatus(Connection connection, long id, String status) throws SQLException {
        return Db.update(connection, "UPDATE activity_application SET status = ?, "
                + "updated_at = CURRENT_TIMESTAMP WHERE id = ?", status, id);
    }

    @Override
    public int delete(long id) {
        return Db.update("DELETE FROM activity_application WHERE id = ?", id);
    }

    @Override
    public List<Application> pendingForApprover(long userId, String stage, String keyword) {
        String status = "LEADER".equals(stage) ? "PENDING_LEADER" : "PENDING_ADVISOR";
        String ownerColumn = "LEADER".equals(stage) ? "c.leader_id" : "c.advisor_id";
        StringBuilder sql = new StringBuilder(SELECT + "WHERE a.status = ? AND " + ownerColumn + " = ? ");
        List<Object> params = new ArrayList<>();
        params.add(status);
        params.add(userId);
        if (keyword != null && !keyword.isBlank()) {
            sql.append("AND (a.title LIKE ? OR a.application_no LIKE ? OR c.name LIKE ?) ");
            String like = "%" + keyword.trim() + "%";
            params.add(like);
            params.add(like);
            params.add(like);
        }
        sql.append("ORDER BY a.submitted_at ASC, a.id ASC");
        return Db.query(sql.toString(), MAPPER, params.toArray());
    }

    @Override
    public boolean applicationNoExists(String no) {
        return Db.count("SELECT COUNT(*) FROM activity_application WHERE application_no = ?", no) > 0;
    }

    private void appendFilters(StringBuilder sql, List<Object> params, long userId, boolean all,
                               ApplicationQuery query) {
        if (!all) {
            sql.append("AND a.applicant_id = ? ");
            params.add(userId);
        }
        if (query.keyword() != null) {
            sql.append("AND (a.title LIKE ? OR a.application_no LIKE ? OR c.name LIKE ?) ");
            String like = "%" + query.keyword() + "%";
            params.add(like);
            params.add(like);
            params.add(like);
        }
        if (query.status() != null) {
            sql.append("AND a.status = ? ");
            params.add(query.status());
        }
        if (query.clubId() != null) {
            sql.append("AND a.club_id = ? ");
            params.add(query.clubId());
        }
    }
}
