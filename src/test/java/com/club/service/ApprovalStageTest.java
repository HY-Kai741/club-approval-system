package com.club.service;

import com.club.common.ApiException;
import com.club.common.AuthUser;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ApprovalStageTest {
    @Test
    void resolvesLeaderBeforeAdvisorWhenBothRolesExist() {
        AuthUser user = new AuthUser(1, "leader", "负责人",
                Set.of("CLUB_LEADER", "ADVISOR"), Set.of());

        assertEquals(ApprovalStage.LEADER, ApprovalStage.current(user));
    }

    @Test
    void exposesExpectedStatusTransitions() {
        assertEquals("PENDING_LEADER", ApprovalStage.LEADER.pendingStatus());
        assertEquals("PENDING_ADVISOR", ApprovalStage.LEADER.approvedStatus());
        assertEquals("PENDING_ADVISOR", ApprovalStage.ADVISOR.pendingStatus());
        assertEquals("APPROVED", ApprovalStage.ADVISOR.approvedStatus());
    }

    @Test
    void rejectsUserWithoutApprovalRole() {
        AuthUser user = new AuthUser(2, "student", "学生", Set.of("STUDENT"), Set.of());

        ApiException exception = assertThrows(ApiException.class, () -> ApprovalStage.current(user));

        assertEquals(403, exception.status());
    }
}
