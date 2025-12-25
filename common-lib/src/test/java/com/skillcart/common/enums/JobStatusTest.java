package com.skillcart.common.enums;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for JobStatus enum state transitions.
 */
@DisplayName("JobStatus State Machine Tests")
class JobStatusTest {

    @Test
    @DisplayName("Should allow transition from CREATED to ASSIGNED")
    void shouldAllowCreatedToAssigned() {
        assertTrue(JobStatus.CREATED.canTransitionTo(JobStatus.ASSIGNED));
    }

    @Test
    @DisplayName("Should allow transition from CREATED to CANCELLED")
    void shouldAllowCreatedToCancelled() {
        assertTrue(JobStatus.CREATED.canTransitionTo(JobStatus.CANCELLED));
    }

    @Test
    @DisplayName("Should not allow transition from CREATED to IN_PROGRESS")
    void shouldNotAllowCreatedToInProgress() {
        assertFalse(JobStatus.CREATED.canTransitionTo(JobStatus.IN_PROGRESS));
    }

    @Test
    @DisplayName("Should allow transition from QUOTE_PENDING to QUOTE_APPROVED")
    void shouldAllowQuotePendingToApproved() {
        assertTrue(JobStatus.QUOTE_PENDING.canTransitionTo(JobStatus.QUOTE_APPROVED));
    }

    @Test
    @DisplayName("Should allow transition from QUOTE_PENDING to QUOTE_REJECTED")
    void shouldAllowQuotePendingToRejected() {
        assertTrue(JobStatus.QUOTE_PENDING.canTransitionTo(JobStatus.QUOTE_REJECTED));
    }

    @Test
    @DisplayName("Should not allow any transition from COMPLETED (terminal state)")
    void shouldNotAllowTransitionFromCompleted() {
        assertFalse(JobStatus.COMPLETED.canTransitionTo(JobStatus.CREATED));
        assertFalse(JobStatus.COMPLETED.canTransitionTo(JobStatus.ASSIGNED));
        assertFalse(JobStatus.COMPLETED.canTransitionTo(JobStatus.CANCELLED));
    }

    @Test
    @DisplayName("Should not allow any transition from CANCELLED (terminal state)")
    void shouldNotAllowTransitionFromCancelled() {
        assertFalse(JobStatus.CANCELLED.canTransitionTo(JobStatus.CREATED));
        assertFalse(JobStatus.CANCELLED.canTransitionTo(JobStatus.ASSIGNED));
        assertFalse(JobStatus.CANCELLED.canTransitionTo(JobStatus.COMPLETED));
    }

    @ParameterizedTest
    @CsvSource({
            "COMPLETED, true",
            "CANCELLED, true",
            "DISPUTED, true",
            "CREATED, false",
            "IN_PROGRESS, false",
            "PAYMENT_PENDING, false"
    })
    @DisplayName("Should correctly identify terminal states")
    void shouldIdentifyTerminalStates(JobStatus status, boolean expectedTerminal) {
        assertEquals(expectedTerminal, status.isTerminal());
    }

    @ParameterizedTest
    @CsvSource({
            "ASSIGNED, true",
            "WORKER_ACCEPTED, true",
            "DIAGNOSIS_IN_PROGRESS, true",
            "IN_PROGRESS, true",
            "CREATED, false",
            "QUOTE_PENDING, false",
            "COMPLETED, false"
    })
    @DisplayName("Should correctly identify states requiring worker action")
    void shouldIdentifyWorkerActionStates(JobStatus status, boolean expectedWorkerAction) {
        assertEquals(expectedWorkerAction, status.requiresWorkerAction());
    }

    @ParameterizedTest
    @CsvSource({
            "QUOTE_PENDING, true",
            "PAYMENT_PENDING, true",
            "CREATED, false",
            "IN_PROGRESS, false",
            "COMPLETED, false"
    })
    @DisplayName("Should correctly identify states requiring customer action")
    void shouldIdentifyCustomerActionStates(JobStatus status, boolean expectedCustomerAction) {
        assertEquals(expectedCustomerAction, status.requiresCustomerAction());
    }

    @Test
    @DisplayName("Should allow full happy path state transitions")
    void shouldAllowHappyPathTransitions() {
        // Simulate full job lifecycle
        assertTrue(JobStatus.CREATED.canTransitionTo(JobStatus.ASSIGNED));
        assertTrue(JobStatus.ASSIGNED.canTransitionTo(JobStatus.WORKER_ACCEPTED));
        assertTrue(JobStatus.WORKER_ACCEPTED.canTransitionTo(JobStatus.WORKER_EN_ROUTE));
        assertTrue(JobStatus.WORKER_EN_ROUTE.canTransitionTo(JobStatus.WORKER_ARRIVED));
        assertTrue(JobStatus.WORKER_ARRIVED.canTransitionTo(JobStatus.DIAGNOSIS_IN_PROGRESS));
        assertTrue(JobStatus.DIAGNOSIS_IN_PROGRESS.canTransitionTo(JobStatus.DIAGNOSIS_COMPLETED));
        assertTrue(JobStatus.DIAGNOSIS_COMPLETED.canTransitionTo(JobStatus.QUOTE_PENDING));
        assertTrue(JobStatus.QUOTE_PENDING.canTransitionTo(JobStatus.QUOTE_APPROVED));
        assertTrue(JobStatus.QUOTE_APPROVED.canTransitionTo(JobStatus.IN_PROGRESS));
        assertTrue(JobStatus.IN_PROGRESS.canTransitionTo(JobStatus.WORK_COMPLETED));
        assertTrue(JobStatus.WORK_COMPLETED.canTransitionTo(JobStatus.PAYMENT_PENDING));
        assertTrue(JobStatus.PAYMENT_PENDING.canTransitionTo(JobStatus.PAID));
        assertTrue(JobStatus.PAID.canTransitionTo(JobStatus.COMPLETED));
    }

    @Test
    @DisplayName("Should allow dispute from multiple states")
    void shouldAllowDisputeTransitions() {
        assertTrue(JobStatus.IN_PROGRESS.canTransitionTo(JobStatus.DISPUTED));
        assertTrue(JobStatus.WORK_COMPLETED.canTransitionTo(JobStatus.DISPUTED));
        assertTrue(JobStatus.PAYMENT_PENDING.canTransitionTo(JobStatus.DISPUTED));
        assertTrue(JobStatus.PAID.canTransitionTo(JobStatus.DISPUTED));
        assertTrue(JobStatus.COMPLETED.canTransitionTo(JobStatus.DISPUTED));
    }

    @Test
    @DisplayName("Should have description for all statuses")
    void shouldHaveDescriptionForAllStatuses() {
        for (JobStatus status : JobStatus.values()) {
            assertNotNull(status.getDescription());
            assertFalse(status.getDescription().isEmpty());
        }
    }
}
