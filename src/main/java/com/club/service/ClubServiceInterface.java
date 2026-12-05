package com.club.service;

import com.club.domain.Club;
import com.club.domain.ClubMember;
import com.club.query.ClubQuery;
import com.club.query.PageResult;
import com.club.query.Pagination;

import java.util.List;

/**
 * 社团和社团成员的业务契约。
 */
public interface ClubServiceInterface {
    PageResult<Club> query(ClubQuery query, Pagination page);

    List<Club> options();

    Club create(String code, String name, String category, String description,
                long leaderId, long advisorId, int status);

    Club update(long id, String code, String name, String category, String description,
                long leaderId, long advisorId, int status);

    void delete(long id);

    List<ClubMember> members(long clubId);

    void addMember(long clubId, long userId);

    void removeMember(long clubId, long userId);
}
