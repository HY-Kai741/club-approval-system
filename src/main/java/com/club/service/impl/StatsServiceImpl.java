package com.club.service.impl;

import com.club.common.Security;
import com.club.dao.StatsDao;
import com.club.service.StatsService;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class StatsServiceImpl implements StatsService {
    private final StatsDao statsDao;

    public StatsServiceImpl(StatsDao statsDao) {
        this.statsDao = statsDao;
    }

    @Override
    public Map<String, Object> dashboard() {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("overview", statsDao.overview(Security.user().id(), Security.user().roles().contains("STUDENT")));
        result.put("latestNotices", statsDao.latestNotices());
        result.put("byClub", statsDao.byClub());
        return result;
    }

    @Override
    public Map<String, Object> overview() {
        return statsDao.overview(Security.user().id(), Security.user().roles().contains("STUDENT"));
    }

    @Override
    public List<Map<String, Object>> byClub() {
        return statsDao.byClub();
    }

    @Override
    public List<Map<String, Object>> monthly(int year) {
        return statsDao.monthly(year);
    }

    @Override
    public Map<String, Object> approvalRate(String from, String to, Long clubId) {
        return statsDao.approvalRate(from, to, clubId);
    }
}
