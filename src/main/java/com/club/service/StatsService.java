package com.club.service;

import com.club.common.Security;
import com.club.dao.StatsDao;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class StatsService {
    private final StatsDao statsDao;

    public StatsService(StatsDao statsDao) {
        this.statsDao = statsDao;
    }

    public Map<String, Object> dashboard() {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("overview", statsDao.overview(Security.user().id(), Security.user().roles().contains("STUDENT")));
        result.put("latestNotices", statsDao.latestNotices());
        result.put("byClub", statsDao.byClub());
        return result;
    }

    public Map<String, Object> overview() {
        return statsDao.overview(Security.user().id(), Security.user().roles().contains("STUDENT"));
    }

    public List<Map<String, Object>> byClub() {
        return statsDao.byClub();
    }

    public List<Map<String, Object>> monthly(int year) {
        return statsDao.monthly(year);
    }

    public Map<String, Object> approvalRate(String from, String to, Long clubId) {
        return statsDao.approvalRate(from, to, clubId);
    }
}
