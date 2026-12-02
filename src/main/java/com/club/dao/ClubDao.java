package com.club.dao;

import com.club.model.Club;
import com.club.model.ClubMember;

import java.util.List;

/**
 * 社团与社团成员的数据访问契约。
 */
public interface ClubDao {
    List<Club> list(String keyword, Integer status, int page, int size);

    long count(String keyword, Integer status);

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
