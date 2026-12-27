package com.elleined.pointofsaleapi.controller;

import com.elleined.pointofsaleapi.dto.APIResponse;
import com.elleined.pointofsaleapi.exception.POSException;
import com.elleined.pointofsaleapi.exception.order.OrderException;
import com.elleined.pointofsaleapi.exception.product.ProductException;
import com.elleined.pointofsaleapi.exception.resource.ResourceException;
import com.elleined.pointofsaleapi.exception.resource.ResourceNotOwnedException;
import com.elleined.pointofsaleapi.exception.user.UserException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindException;
import org.springframework.validation.ObjectError;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.util.List;

@ControllerAdvice
public class ExceptionController {

    @ExceptionHandler(ResourceNotOwnedException.class)
    public ResponseEntity<APIResponse> handleResourceNotOwnedException(ResourceNotOwnedException ex) {
        var responseMessage = new APIResponse(HttpStatus.FORBIDDEN, ex.getMessage());
        return new ResponseEntity<>(responseMessage, HttpStatus.FORBIDDEN);
    }

    @ExceptionHandler(ResourceException.class)
    public ResponseEntity<APIResponse> handleResourceException(ResourceException ex) {
        var responseMessage = new APIResponse(HttpStatus.NOT_FOUND, ex.getMessage());
        return new ResponseEntity<>(responseMessage, HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler({
            UserException.class,
            ProductException.class,
            OrderException.class,
            POSException.class,
    })
    public ResponseEntity<APIResponse> handleSystemException(RuntimeException ex) {
        var responseMessage = new APIResponse(HttpStatus.BAD_REQUEST, ex.getMessage());
        return new ResponseEntity<>(responseMessage, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(BindException.class)
    public ResponseEntity<List<APIResponse>> handleBindException(BindException ex) {
        List<APIResponse> errors = ex.getBindingResult().getAllErrors().stream()
                .map(ObjectError::getDefaultMessage)
                .map(errorMessage -> new APIResponse(HttpStatus.BAD_REQUEST, errorMessage))
                .toList();
        return new ResponseEntity<>(errors, HttpStatus.BAD_REQUEST);
    }
}