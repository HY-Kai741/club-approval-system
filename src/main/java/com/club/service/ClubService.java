package com.club.service;

import com.club.model.Club;
import com.club.model.ClubMember;
import com.club.model.PageResult;

import java.util.List;

/**
 * 社团和社团成员的业务契约。
 */
public interface ClubService {
    PageResult<Club> list(String keyword, Integer status, int page, int size);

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
