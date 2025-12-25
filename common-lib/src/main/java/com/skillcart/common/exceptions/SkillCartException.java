package com.skillcart.common.exceptions;

import lombok.Getter;

/**
 * Base exception class for all SkillCart custom exceptions.
 */
@Getter
public class SkillCartException extends RuntimeException {

    private final String errorCode;
    private final int httpStatus;

    public SkillCartException(String message, String errorCode, int httpStatus) {
        super(message);
        this.errorCode = errorCode;
        this.httpStatus = httpStatus;
    }

    public SkillCartException(String message, String errorCode, int httpStatus, Throwable cause) {
        super(message, cause);
        this.errorCode = errorCode;
        this.httpStatus = httpStatus;
    }
}
