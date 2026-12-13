
    package com.example.TaskManagement.Exception;

    import jakarta.servlet.http.HttpServletRequest;

    import org.junit.jupiter.api.BeforeEach;
    import org.junit.jupiter.api.Test;
    import org.springframework.mock.http.MockHttpInputMessage;
    import org.springframework.dao.DataIntegrityViolationException;
    import org.springframework.http.HttpStatus;
    import org.springframework.http.converter.HttpMessageNotReadableException;
    import org.springframework.web.bind.MethodArgumentNotValidException;
    import org.springframework.validation.BindingResult;
    import org.springframework.validation.FieldError;

    import java.util.List;

    import static org.junit.jupiter.api.Assertions.*;
    import static org.mockito.Mockito.*;

    class GlobalExceptionHandlerTest {

        private GlobalExceptionHandler handler;
        private HttpServletRequest request;

        @BeforeEach
        void setUp() {
            handler = new GlobalExceptionHandler();

            request = mock(HttpServletRequest.class);

            when(request.getRequestURI())
                    .thenReturn("/api/tasks/1");
        }

        @Test
        void handleNotFoundTest() {

            ResourceNotFoundException exception =
                    new ResourceNotFoundException("Task not found");

            var response =
                    handler.handleNotFound(exception, request);

            assertEquals(
                    HttpStatus.NOT_FOUND,
                    response.getStatusCode()
            );

            assertEquals(
                    "Task not found",
                    response.getBody().getMessage()
            );
        }

        @Test
        void handleDuplicateTest() {

            DuplicateResourceException exception =
                    new DuplicateResourceException("Duplicate user");

            var response =
                    handler.handleDuplicate(exception, request);

            assertEquals(
                    HttpStatus.CONFLICT,
                    response.getStatusCode()
            );

            assertEquals(
                    "Duplicate user",
                    response.getBody().getMessage()
            );
        }

        @Test
        void handleInvalidTaskTest() {

            InvalidTaskException exception =
                    new InvalidTaskException("Invalid task");

            var response =
                    handler.handleInvalidTask(exception, request);

            assertEquals(
                    HttpStatus.BAD_REQUEST,
                    response.getStatusCode()
            );

            assertEquals(
                    "Invalid task",
                    response.getBody().getMessage()
            );
        }

        @Test
        void handleValidationTest() {

            MethodArgumentNotValidException exception =
                    mock(MethodArgumentNotValidException.class);

            BindingResult bindingResult =
                    mock(BindingResult.class);

            FieldError fieldError =
                    new FieldError(
                            "taskRequestDTO",
                            "title",
                            "Title is required"
                    );

            when(exception.getBindingResult())
                    .thenReturn(bindingResult);

            when(bindingResult.getFieldErrors())
                    .thenReturn(List.of(fieldError));

            var response =
                    handler.handleValidation(exception, request);

            assertEquals(
                    HttpStatus.BAD_REQUEST,
                    response.getStatusCode()
            );

            assertEquals(
                    "Validation failed",
                    response.getBody().getMessage()
            );

            assertEquals(
                    "Title is required",
                    response.getBody()
                            .getValidationErrors()
                            .get("title")
            );
        }

        @Test
        void handleInvalidJsonTest() {

            HttpMessageNotReadableException exception =
                    new HttpMessageNotReadableException(
                            "Invalid JSON",
                            new org.springframework.mock.http.MockHttpInputMessage(
                                    new byte[0]
                            )
                    );

            var response =
                    handler.handleInvalidJson(exception, request);

            assertEquals(
                    HttpStatus.BAD_REQUEST,
                    response.getStatusCode()
            );

            assertEquals(
                    "Invalid request body or data format",
                    response.getBody().getMessage()
            );
        }

        @Test
        void handleDatabaseErrorTest() {

            DataIntegrityViolationException exception =
                    new DataIntegrityViolationException(
                            "Database error"
                    );

            var response =
                    handler.handleDatabaseError(exception, request);

            assertEquals(
                    HttpStatus.CONFLICT,
                    response.getStatusCode()
            );

            assertEquals(
                    "Database constraint violation",
                    response.getBody().getMessage()
            );
        }

        @Test
        void handleAllExceptionsTest() {

            Exception exception =
                    new RuntimeException("Unexpected error");

            var response =
                    handler.handleAllExceptions(exception, request);

            assertEquals(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    response.getStatusCode()
            );

            assertEquals(
                    "An unexpected error occurred",
                    response.getBody().getMessage()
            );
        }
    }
