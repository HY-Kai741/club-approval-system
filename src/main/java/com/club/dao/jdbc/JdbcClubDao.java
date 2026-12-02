package com.club.dao.jdbc;

import com.club.common.Dates;
import com.club.common.Db;
import com.club.dao.ClubDao;
import com.club.model.Club;
import com.club.model.ClubMember;

import java.util.ArrayList;
import java.util.List;

public class JdbcClubDao implements ClubDao {
    private static final String SELECT = "SELECT c.id, c.club_code, c.name, c.category, c.description, "
            + "c.leader_id, leader.real_name AS leader_name, c.advisor_id, advisor.real_name AS advisor_name, "
            + "c.status, c.created_at, "
            + "(SELECT COUNT(*) FROM club_member cm WHERE cm.club_id = c.id AND cm.status = 1) AS member_count "
            + "FROM club c JOIN sys_user leader ON leader.id = c.leader_id "
            + "JOIN sys_user advisor ON advisor.id = c.advisor_id ";

    private static final Db.RowMapper<Club> MAPPER = (rs, row) -> new Club(
            rs.getLong("id"),
            rs.getString("club_code"),
            rs.getString("name"),
            rs.getString("category"),
            rs.getString("description"),
            rs.getLong("leader_id"),
            rs.getString("leader_name"),
            rs.getLong("advisor_id"),
            rs.getString("advisor_name"),
            rs.getInt("status"),
            rs.getLong("member_count"),
            Dates.second(rs.getTimestamp("created_at"))
    );

    @Override
    public List<Club> list(String keyword, Integer status, int page, int size) {
        StringBuilder sql = new StringBuilder(SELECT + "WHERE 1 = 1 ");
        List<Object> params = new ArrayList<>();
        appendFilters(sql, params, keyword, status);
        sql.append("ORDER BY c.id DESC LIMIT ? OFFSET ?");
        params.add(size);
        params.add((page - 1) * size);
        return Db.query(sql.toString(), MAPPER, params.toArray());
    }

    @Override
    public long count(String keyword, Integer status) {
        StringBuilder sql = new StringBuilder("SELECT COUNT(*) FROM club c WHERE 1 = 1 ");
        List<Object> params = new ArrayList<>();
        appendFilters(sql, params, keyword, status);
        return Db.count(sql.toString(), params.toArray());
    }

    @Override
    public Club find(long id) {
        return Db.queryOne(SELECT + "WHERE c.id = ?", MAPPER, id);
    }

    @Override
    public List<Club> options() {
        return Db.query(SELECT + "WHERE c.status = 1 ORDER BY c.name", MAPPER);
    }

    @Override
    public boolean existsCode(String code, long excludeId) {
        return Db.count("SELECT COUNT(*) FROM club WHERE club_code = ? AND id <> ?", code, excludeId) > 0;
    }

    @Override
    public boolean existsName(String name, long excludeId) {
        return Db.count("SELECT COUNT(*) FROM club WHERE name = ? AND id <> ?", name, excludeId) > 0;
    }

    @Override
    public long insert(String code, String name, String category, String description,
                       long leaderId, long advisorId, int status) {
        return Db.insert("INSERT INTO club "
                        + "(club_code, name, category, description, leader_id, advisor_id, status) "
                        + "VALUES (?, ?, ?, ?, ?, ?, ?)",
                code, name, category, description, leaderId, advisorId, status);
    }

    @Override
    public int update(long id, String code, String name, String category, String description,
                      long leaderId, long advisorId, int status) {
        return Db.update("UPDATE club SET club_code = ?, name = ?, category = ?, description = ?, "
                        + "leader_id = ?, advisor_id = ?, status = ?, updated_at = CURRENT_TIMESTAMP WHERE id = ?",
                code, name, category, description, leaderId, advisorId, status, id);
    }

    @Override
    public int delete(long id) {
        return Db.update("DELETE FROM club WHERE id = ?", id);
    }

    @Override
    public List<ClubMember> members(long clubId) {
        return Db.query("SELECT cm.id, cm.club_id, cm.user_id, u.username, u.real_name, u.student_no, "
                        + "cm.status, cm.joined_at FROM club_member cm "
                        + "JOIN sys_user u ON u.id = cm.user_id WHERE cm.club_id = ? "
                        + "ORDER BY cm.id DESC",
                (rs, row) -> new ClubMember(
                        rs.getLong("id"),
                        rs.getLong("club_id"),
                        rs.getLong("user_id"),
                        rs.getString("username"),
                        rs.getString("real_name"),
                        rs.getString("student_no"),
                        rs.getInt("status"),
                        Dates.second(rs.getTimestamp("joined_at"))
                ), clubId);
    }

    @Override
    public boolean isMember(long clubId, long userId) {
        return Db.count("SELECT COUNT(*) FROM club_member WHERE club_id = ? AND user_id = ?",
                clubId, userId) > 0;
    }

    @Override
    public long addMember(long clubId, long userId) {
        return Db.insert("INSERT INTO club_member (club_id, user_id, status) VALUES (?, ?, 1)",
                clubId, userId);
    }

    @Override
    public int removeMember(long clubId, long userId) {
        return Db.update("DELETE FROM club_member WHERE club_id = ? AND user_id = ?", clubId, userId);
    }

    @Override
    public boolean isLeader(long clubId, long userId) {
        return Db.count("SELECT COUNT(*) FROM club WHERE id = ? AND leader_id = ? AND status = 1",
                clubId, userId) > 0;
    }

    @Override
    public boolean isAdvisor(long clubId, long userId) {
        return Db.count("SELECT COUNT(*) FROM club WHERE id = ? AND advisor_id = ? AND status = 1",
                clubId, userId) > 0;
    }

    private void appendFilters(StringBuilder sql, List<Object> params, String keyword, Integer status) {
        if (keyword != null && !keyword.isBlank()) {
            sql.append("AND (c.name LIKE ? OR c.club_code LIKE ? OR c.category LIKE ?) ");
            String like = "%" + keyword.trim() + "%";
            params.add(like);
            params.add(like);
            params.add(like);
        }
        if (status != null) {
            sql.append("AND c.status = ? ");
            params.add(status);
        }
    }
}
