package com.skillcart.common.exceptions;

/**
 * Exception thrown when an invalid state transition is attempted.
 */
public class InvalidStateTransitionException extends SkillCartException {

    public InvalidStateTransitionException(String message) {
        super(message, "INVALID_STATE_TRANSITION", 400);
    }

    public InvalidStateTransitionException(String currentState, String targetState) {
        super(String.format("Invalid state transition from %s to %s", currentState, targetState),
                "INVALID_STATE_TRANSITION", 400);
    }
}
