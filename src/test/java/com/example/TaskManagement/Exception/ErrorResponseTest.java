package com.example.TaskManagement.Exception;

    import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
// Testing automatic Jenkins CI trigger
class ErrorResponseTest {

    @Test
    void defaultConstructorTest() {
        ErrorResponse errorResponse = new ErrorResponse();

        assertNotNull(errorResponse);
    }

    @Test
    void parameterizedConstructorTest() {

        LocalDateTime timestamp = LocalDateTime.now();

        Map<String, String> validationErrors = new HashMap<>();
        validationErrors.put("title", "Title is required");

        ErrorResponse errorResponse = new ErrorResponse(
                timestamp,
                400,
                "Bad Request",
                "Invalid input",
                "/api/tasks",
                validationErrors
        );

        assertEquals(timestamp, errorResponse.getTimestamp());
        assertEquals(400, errorResponse.getStatus());
        assertEquals("Bad Request", errorResponse.getError());
        assertEquals("Invalid input", errorResponse.getMessage());
        assertEquals("/api/tasks", errorResponse.getPath());
        assertEquals(validationErrors, errorResponse.getValidationErrors());
    }

    @Test
    void gettersAndSettersTest() {

        ErrorResponse errorResponse = new ErrorResponse();

        LocalDateTime timestamp = LocalDateTime.now();

        Map<String, String> validationErrors = new HashMap<>();
        validationErrors.put("description", "Description is required");

        errorResponse.setTimestamp(timestamp);
        errorResponse.setStatus(404);
        errorResponse.setError("Not Found");
        errorResponse.setMessage("Resource not found");
        errorResponse.setPath("/api/users/1");
        errorResponse.setValidationErrors(validationErrors);

        assertEquals(timestamp, errorResponse.getTimestamp());
        assertEquals(404, errorResponse.getStatus());
        assertEquals("Not Found", errorResponse.getError());
        assertEquals("Resource not found", errorResponse.getMessage());
        assertEquals("/api/users/1", errorResponse.getPath());
        assertEquals(validationErrors, errorResponse.getValidationErrors());
    }
}
