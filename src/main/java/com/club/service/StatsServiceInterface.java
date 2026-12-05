package com.club.service;

import java.util.List;
import java.util.Map;

/**
 * 统计驾驶舱查询的业务契约。
 */
public interface StatsServiceInterface {
    Map<String, Object> dashboard();

    Map<String, Object> overview();

    List<Map<String, Object>> byClub();

    List<Map<String, Object>> monthly(int year);

    Map<String, Object> approvalRate(String from, String to, Long clubId);
}