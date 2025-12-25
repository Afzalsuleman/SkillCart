package com.skillcart.common.enums;

/**
 * Payment transaction states for SkillCart payment processing.
 */
public enum PaymentStatus {
    PENDING("Payment initiated, awaiting confirmation"),
    PROCESSING("Payment is being processed"),
    SUCCESS("Payment completed successfully"),
    FAILED("Payment failed"),
    REFUNDED("Payment refunded to customer"),
    REFUND_PENDING("Refund initiated, awaiting confirmation"),
    REFUND_FAILED("Refund attempt failed");

    private final String description;

    PaymentStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }

    /**
     * Validates if transition from current state to target state is allowed.
     */
    public boolean canTransitionTo(PaymentStatus targetStatus) {
        return switch (this) {
            case PENDING -> targetStatus == PROCESSING || targetStatus == FAILED;
            case PROCESSING -> targetStatus == SUCCESS || targetStatus == FAILED;
            case SUCCESS -> targetStatus == REFUND_PENDING;
            case FAILED -> targetStatus == PENDING; // Allow retry
            case REFUND_PENDING -> targetStatus == REFUNDED || targetStatus == REFUND_FAILED;
            case REFUNDED, REFUND_FAILED -> false; // Terminal states
        };
    }

    /**
     * Checks if the status is a terminal state.
     */
    public boolean isTerminal() {
        return this == SUCCESS || this == REFUNDED || this == REFUND_FAILED;
    }

    /**
     * Checks if the status indicates a successful payment.
     */
    public boolean isSuccessful() {
        return this == SUCCESS;
    }
}
