package com.club.domain;

public record ApplicationLock(long id, long applicantId, long clubId, String status) {
}
