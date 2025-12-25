package com.skillcart.common.enums;

/**
 * Job lifecycle states as per SkillCart requirements.
 * State transitions are strictly enforced in job-service.
 */
public enum JobStatus {
    // Initial states
    CREATED("Job created, waiting for worker assignment"),
    ASSIGNED("Worker assigned to job"),

    // Worker acceptance states
    WORKER_ACCEPTED("Worker accepted the job"),
    WORKER_EN_ROUTE("Worker is traveling to location"),
    WORKER_ARRIVED("Worker arrived at location"),

    // Diagnosis phase
    DIAGNOSIS_IN_PROGRESS("Worker performing diagnosis"),
    DIAGNOSIS_COMPLETED("Diagnosis complete, quote provided"),

    // Quote approval
    QUOTE_PENDING("Waiting for customer quote approval"),
    QUOTE_APPROVED("Customer approved the quote"),
    QUOTE_REJECTED("Customer rejected the quote"),

    // Work execution
    IN_PROGRESS("Work in progress"),
    WORK_COMPLETED("Work marked as complete by worker"),

    // Payment states
    PAYMENT_PENDING("Payment pending from customer"),
    PAID("Payment completed"),

    // Terminal states
    COMPLETED("Job completed successfully"),
    CANCELLED("Job cancelled"),
    DISPUTED("Job under dispute");

    private final String description;

    JobStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }

    /**
     * Validates if transition from current state to target state is allowed.
     *
     * @param targetStatus the target status
     * @return true if transition is valid
     */
    public boolean canTransitionTo(JobStatus targetStatus) {
        return switch (this) {
            case CREATED -> targetStatus == ASSIGNED || targetStatus == CANCELLED;
            case ASSIGNED -> targetStatus == WORKER_ACCEPTED || targetStatus == CANCELLED;
            case WORKER_ACCEPTED -> targetStatus == WORKER_EN_ROUTE || targetStatus == CANCELLED;
            case WORKER_EN_ROUTE -> targetStatus == WORKER_ARRIVED || targetStatus == CANCELLED;
            case WORKER_ARRIVED -> targetStatus == DIAGNOSIS_IN_PROGRESS || targetStatus == CANCELLED;
            case DIAGNOSIS_IN_PROGRESS -> targetStatus == DIAGNOSIS_COMPLETED || targetStatus == CANCELLED;
            case DIAGNOSIS_COMPLETED -> targetStatus == QUOTE_PENDING || targetStatus == CANCELLED;
            case QUOTE_PENDING -> targetStatus == QUOTE_APPROVED || targetStatus == QUOTE_REJECTED || targetStatus == CANCELLED;
            case QUOTE_APPROVED -> targetStatus == IN_PROGRESS || targetStatus == CANCELLED;
            case QUOTE_REJECTED -> targetStatus == CANCELLED;
            case IN_PROGRESS -> targetStatus == WORK_COMPLETED || targetStatus == CANCELLED || targetStatus == DISPUTED;
            case WORK_COMPLETED -> targetStatus == PAYMENT_PENDING || targetStatus == DISPUTED;
            case PAYMENT_PENDING -> targetStatus == PAID || targetStatus == DISPUTED;
            case PAID -> targetStatus == COMPLETED || targetStatus == DISPUTED;
            case COMPLETED -> targetStatus == DISPUTED;
            case CANCELLED, DISPUTED -> false; // Terminal states
        };
    }

    /**
     * Checks if the status is a terminal state.
     */
    public boolean isTerminal() {
        return this == COMPLETED || this == CANCELLED || this == DISPUTED;
    }

    /**
     * Checks if the status requires worker action.
     */
    public boolean requiresWorkerAction() {
        return this == ASSIGNED || this == WORKER_ACCEPTED ||
               this == DIAGNOSIS_IN_PROGRESS || this == IN_PROGRESS;
    }

    /**
     * Checks if the status requires customer action.
     */
    public boolean requiresCustomerAction() {
        return this == QUOTE_PENDING || this == PAYMENT_PENDING;
    }
}
