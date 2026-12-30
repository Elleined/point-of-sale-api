package com.elleined.pointofsaleapi.controller;

import com.elleined.pointofsaleapi.dto.APIResponse;
import com.elleined.pointofsaleapi.exception.POSException;
import com.elleined.pointofsaleapi.exception.resource.ResourceException;
import com.elleined.pointofsaleapi.exception.resource.ResourceNotOwnedException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindException;
import org.springframework.validation.ObjectError;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.util.List;
import java.util.Objects;

@ControllerAdvice
public class ExceptionController {

    @ExceptionHandler(ResourceNotOwnedException.class)
    public ResponseEntity<APIResponse> handleResourceNotOwnedException(ResourceNotOwnedException ex) {
        return buildResponse(HttpStatus.FORBIDDEN, ex);
    }

    @ExceptionHandler(ResourceException.class)
    public ResponseEntity<APIResponse> handleResourceException(ResourceException ex) {
        return buildResponse(HttpStatus.NOT_FOUND, ex);
    }

    @ExceptionHandler(POSException.class)
    public ResponseEntity<APIResponse> handleSystemException(RuntimeException ex) {
        return buildResponse(HttpStatus.BAD_REQUEST, ex);
    }

    @ExceptionHandler(BindException.class)
    public ResponseEntity<List<APIResponse>> handleBindException(BindException ex) {
        List<APIResponse> errors = ex.getBindingResult().getAllErrors().stream()
                .map(ObjectError::getDefaultMessage)
                .map(errorMessage -> new APIResponse(
                        HttpStatus.BAD_REQUEST,
                        Objects.requireNonNullElse(errorMessage, "Validation error")))
                .toList();
        return ResponseEntity.badRequest().body(errors);
    }

    private ResponseEntity<APIResponse> buildResponse(HttpStatus status, RuntimeException ex) {
        String message = Objects.requireNonNullElse(ex.getMessage(), status.getReasonPhrase());
        return ResponseEntity.status(status).body(new APIResponse(status, message));
    }
}