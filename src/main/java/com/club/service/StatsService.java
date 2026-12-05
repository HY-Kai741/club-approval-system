package com.club.service;

import com.club.util.Security;
import com.club.dao.StatsDaoInterface;
import com.club.factory.DaoFactory;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class StatsService implements StatsServiceInterface {
    private final StatsDaoInterface statsDao;

    public StatsService() {
        this.statsDao = DaoFactory.getInstance().getStatsDao();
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
