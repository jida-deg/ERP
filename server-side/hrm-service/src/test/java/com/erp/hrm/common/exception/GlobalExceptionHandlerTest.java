package com.erp.hrm.common.exception;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;

import com.erp.hrm.common.response.ErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

class GlobalExceptionHandlerTest {

    @Test
    void unreadableRequestBodyReturnsBadRequest() {
        GlobalExceptionHandler handler = new GlobalExceptionHandler();
        HttpServletRequest request =
                new MockHttpServletRequest("POST", "/api/v1/employees");

        ResponseEntity<ErrorResponse> response =
                handler.handleUnreadableRequestBody(
                        mock(HttpMessageNotReadableException.class),
                        request
                );

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Request body is invalid", response.getBody().message());
    }

    @Test
    void invalidPathParameterReturnsBadRequest() {
        GlobalExceptionHandler handler = new GlobalExceptionHandler();
        HttpServletRequest request =
                new MockHttpServletRequest("GET", "/api/v1/positions/id");

        ResponseEntity<ErrorResponse> response =
                handler.handleArgumentTypeMismatch(
                        mock(MethodArgumentTypeMismatchException.class),
                        request
                );

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals(
                "A request parameter has an invalid value.",
                response.getBody().message()
        );
    }
}
