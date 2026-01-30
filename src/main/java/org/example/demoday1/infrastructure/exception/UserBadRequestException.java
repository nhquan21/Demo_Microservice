package org.example.demoday1.infrastructure.exception;

import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = false)
@AllArgsConstructor
public class UserBadRequestException extends RuntimeException {
    private final String message;
}
