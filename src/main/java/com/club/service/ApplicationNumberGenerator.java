package com.club.service;

import com.club.dao.ApplicationDaoInterface;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.ThreadLocalRandom;

public final class ApplicationNumberGenerator {
    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
    private final ApplicationDaoInterface applicationDao;

    public ApplicationNumberGenerator(ApplicationDaoInterface applicationDao) {
        this.applicationDao = applicationDao;
    }

    public String next() {
        String base = "APP" + LocalDateTime.now().format(FORMAT)
                + String.format("%03d", ThreadLocalRandom.current().nextInt(1000));
        if (!applicationDao.applicationNoExists(base)) {
            return base;
        }
        for (int suffix = 1; suffix <= 9; suffix++) {
            String candidate = base + "-" + suffix;
            if (!applicationDao.applicationNoExists(candidate)) {
                return candidate;
            }
        }
        throw new IllegalStateException("无法生成唯一的申请编号");
    }
}
