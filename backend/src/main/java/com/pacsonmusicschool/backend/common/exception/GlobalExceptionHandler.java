package com.pacsonmusicschool.backend.common.exception;


import java.time.Instant;

import com.pacsonmusicschool.backend.common.exception.builder.ApiException;
import com.pacsonmusicschool.backend.common.exception.builder.ErrorCode;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;


import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    @ExceptionHandler(NotFoundException.class)
    public ProblemDetail handleNotFound(NotFoundException ex) {
        log.warn("NotFoundException: {}", ex.getMessage());
        return build(HttpStatus.NOT_FOUND, ex);
    }

    @ExceptionHandler(BusinessRuleException.class)
    public ProblemDetail handleBusinessRule(BusinessRuleException ex) {
        log.warn("BusinessRuleException: {}", ex.getMessage());
        return build(HttpStatus.UNPROCESSABLE_CONTENT, ex);
    }

    @ExceptionHandler(ConflictException.class)
    public ProblemDetail handleConflict(ConflictException ex) {
        log.warn("ConflictException: {}", ex.getMessage());
        return build(HttpStatus.CONFLICT, ex);
    }

    @ExceptionHandler(Exception.class)
    public ProblemDetail handleGeneric(Exception ex) {
        log.error("Unexpected error occurred", ex);
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.INTERNAL_SERVER_ERROR, "An unexpected error occurred");
        problem.setProperty("code", ErrorCode.INTERNAL_ERROR.name());
        problem.setProperty("timestamp", Instant.now());
        return problem;
    }

    @ExceptionHandler(BadCredentialsException.class)
    public ProblemDetail handleBadCredentialsException(BadCredentialsException ex) {
        log.warn("BadCredentialsException: {}", ex.getMessage());
        return build(HttpStatus.UNAUTHORIZED, ex);
    }

    @ExceptionHandler(BadTokenException.class)
    public ProblemDetail handleBadTokenException(BadTokenException ex) {
        log.warn("BadTokenException: {}", ex.getMessage());
        return build(HttpStatus.UNAUTHORIZED, ex);
    }

    private ProblemDetail build(HttpStatus status, ApiException ex) {
    log.warn("{} {}: {}", status.value(), ex.getErrorCode(), ex.getMessage());
    ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, ex.getMessage());
    problem.setProperty("code", ex.getErrorCode().name());
    problem.setProperty("timestamp", Instant.now());
    return problem;
    }
}
    
