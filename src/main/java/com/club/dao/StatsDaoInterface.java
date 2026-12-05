package com.club.dao;

import java.util.List;
import java.util.Map;

/**
 * 统计查询的数据访问契约。
 */
public interface StatsDaoInterface {
    Map<String, Object> overview(long userId, boolean student);

    List<Map<String, Object>> byClub();

    List<Map<String, Object>> monthly(int year);

    Map<String, Object> approvalRate(String from, String to, Long clubId);

    List<Map<String, Object>> latestNotices();
}