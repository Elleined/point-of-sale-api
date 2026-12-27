package com.elleined.pointofsaleapi.controller;

import com.elleined.pointofsaleapi.dto.APIResponse;
import com.elleined.pointofsaleapi.exception.POSException;
import com.elleined.pointofsaleapi.exception.order.OrderException;
import com.elleined.pointofsaleapi.exception.product.ProductException;
import com.elleined.pointofsaleapi.exception.resource.ResourceNotFoundException;
import com.elleined.pointofsaleapi.exception.resource.ResourceNotOwnedException;
import com.elleined.pointofsaleapi.exception.user.UserException;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.BindException;
import org.springframework.validation.ObjectError;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class ExceptionControllerTest {

    private final ExceptionController exceptionController = new ExceptionController();

    @Test
    void handleResourceNotOwnedException_returnsForbiddenWithMessage() {
        // Arrange
        ResourceNotOwnedException exception = new ResourceNotOwnedException("Resource not owned");

        // Act
        ResponseEntity<APIResponse> response = exceptionController.handleResourceNotOwnedException(exception);

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getStatus()).isEqualTo(HttpStatus.FORBIDDEN);
        assertThat(response.getBody().getMessage()).isEqualTo("Resource not owned");
    }

    @Test
    void handleResourceException_returnsNotFoundWithMessage() {
        // Arrange
        ResourceNotFoundException exception = new ResourceNotFoundException("Product not found");

        // Act
        ResponseEntity<APIResponse> response = exceptionController.handleResourceException(exception);

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getStatus()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody().getMessage()).isEqualTo("Product not found");
    }

    @Test
    void handleSystemException_posDomainExceptions_returnBadRequest() {
        // Arrange
        RuntimeException userEx = new UserException("Invalid user");
        RuntimeException productEx = new ProductException("Invalid product");
        RuntimeException orderEx = new OrderException("Invalid order");
        RuntimeException posEx = new POSException("POS error");

        // Act
        ResponseEntity<APIResponse> userResponse = exceptionController.handleSystemException(userEx);
        ResponseEntity<APIResponse> productResponse = exceptionController.handleSystemException(productEx);
        ResponseEntity<APIResponse> orderResponse = exceptionController.handleSystemException(orderEx);
        ResponseEntity<APIResponse> posResponse = exceptionController.handleSystemException(posEx);

        // Assert
        assertThat(userResponse.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(productResponse.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(orderResponse.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(posResponse.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(posResponse.getBody()).isNotNull();
        assertThat(posResponse.getBody().getMessage()).isEqualTo("POS error");
    }

    @Test
    void handleBindException_multipleErrors_returnsBadRequestWithAllMessages() {
        // Arrange
        BeanPropertyBindingResult bindingResult = new BeanPropertyBindingResult(new Object(), "request");
        bindingResult.addError(new ObjectError("request", "Name is required"));
        bindingResult.addError(new ObjectError("request", "Price must be positive"));
        BindException bindException = new BindException(bindingResult);

        // Act
        ResponseEntity<List<APIResponse>> response = exceptionController.handleBindException(bindException);

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody())
                .isNotNull()
                .extracting(APIResponse::getMessage)
                .containsExactly("Name is required", "Price must be positive");
    }

    @Test
    void handleBindException_noErrors_returnsBadRequestWithEmptyList() {
        // Arrange
        BeanPropertyBindingResult bindingResult = new BeanPropertyBindingResult(new Object(), "request");
        BindException bindException = new BindException(bindingResult);

        // Act
        ResponseEntity<List<APIResponse>> response = exceptionController.handleBindException(bindException);

        // Assert
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).isNotNull().isEmpty();
    }
}
