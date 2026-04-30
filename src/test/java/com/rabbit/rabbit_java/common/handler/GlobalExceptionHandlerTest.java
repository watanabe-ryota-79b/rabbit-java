package com.rabbit.rabbit_java.common.handler;

import com.rabbit.rabbit_java.common.dto.ErrorResponse;
import com.rabbit.rabbit_java.common.exception.AppException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindException;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.validation.MapBindingResult;

import java.util.HashMap;

import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(MockitoExtension.class)
class GlobalExceptionHandlerTest {

    private GlobalExceptionHandler handler;

    @BeforeEach
    void setUp() {
        handler = new GlobalExceptionHandler();
    }

    @Test
    void handleAppException_returnsStatusAndMessageFromException() {
        AppException e = new AppException(HttpStatus.NOT_FOUND, "resource not found");

        ResponseEntity<ErrorResponse> response = handler.handleAppException(e);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getStatus()).isEqualTo(404);
        assertThat(response.getBody().getMessage()).isEqualTo("resource not found");
    }

    @Test
    void handleBindException_returns400WithFieldErrors() {
        BindingResult bindingResult = new MapBindingResult(new HashMap<>(), "request");
        bindingResult.addError(new FieldError("request", "value", "must be less than or equal to 100"));
        BindException e = new BindException(bindingResult);

        ResponseEntity<ErrorResponse> response = handler.handleBindException(e);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getStatus()).isEqualTo(400);
        assertThat(response.getBody().getMessage()).contains("value").contains("must be less than or equal to 100");
    }

    @Test
    void handleException_returns500WithGenericMessage() {
        Exception e = new RuntimeException("unexpected error");

        ResponseEntity<ErrorResponse> response = handler.handleException(e);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getStatus()).isEqualTo(500);
        assertThat(response.getBody().getMessage()).isEqualTo("Internal Server Error");
    }
}
