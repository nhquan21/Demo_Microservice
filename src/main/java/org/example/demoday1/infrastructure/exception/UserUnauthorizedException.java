package org.example.demoday1.infrastructure.exception;

import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@AllArgsConstructor
public class UserUnauthorizedException extends RuntimeException {
    private final String message;
}
