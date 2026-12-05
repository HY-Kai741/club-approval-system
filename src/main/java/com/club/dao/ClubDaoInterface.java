package com.club.dao;

import com.club.domain.Club;
import com.club.domain.ClubMember;
import com.club.query.ClubQuery;
import com.club.query.Pagination;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/**
 * 社团与社团成员的数据访问契约。
 */
public interface ClubDaoInterface {
    List<Club> findPage(Connection connection, ClubQuery query, Pagination page)
            throws SQLException;

    long count(Connection connection, ClubQuery query) throws SQLException;

    Club find(long id);

    List<Club> options();

    boolean existsCode(String code, long excludeId);

    boolean existsName(String name, long excludeId);

    long insert(String code, String name, String category, String description,
                long leaderId, long advisorId, int status);

    int update(long id, String code, String name, String category, String description,
               long leaderId, long advisorId, int status);

    int delete(long id);

    List<ClubMember> members(long clubId);

    boolean isMember(long clubId, long userId);

    long addMember(long clubId, long userId);

    int removeMember(long clubId, long userId);

    boolean isLeader(long clubId, long userId);

    boolean isAdvisor(long clubId, long userId);
}
