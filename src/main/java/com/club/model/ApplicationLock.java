package com.club.model;

public record ApplicationLock(long id, long applicantId, long clubId, String status) {
}
