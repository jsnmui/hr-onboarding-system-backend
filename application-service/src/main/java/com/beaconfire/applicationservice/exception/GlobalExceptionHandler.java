package com.beaconfire.applicationservice.exception;

import com.beaconfire.applicationservice.dto.DataResponse;
import com.beaconfire.applicationservice.dto.FormUpdateResponse;
import com.beaconfire.applicationservice.dto.ServiceResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.time.ZonedDateTime;
import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(EmployeeNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleEmployeeNotFound(EmployeeNotFoundException ex) {
        Map<String, Object> error = new HashMap<>();
        error.put("message", ex.getMessage());
        error.put("status", HttpStatus.NOT_FOUND.value());
        error.put("timestamp", ZonedDateTime.now());
        return new ResponseEntity<>(error, HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(WorkflowNotFoundException.class)
    public ResponseEntity<FormUpdateResponse> handleWorkflowNotFound(WorkflowNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
                new FormUpdateResponse(false, ex.getMessage(), null, null)
        );
    }

    @ExceptionHandler(WorkflowAlreadySubmittedException.class)
    public ResponseEntity<FormUpdateResponse> handleWorkflowAlreadySubmitted(WorkflowAlreadySubmittedException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
                new FormUpdateResponse(
                        false,
                        ex.getMessage(),
                        null,
                        null
                )
        );
    }

    @ExceptionHandler(UserNotLoggedInException.class)
    public ResponseEntity<Map<String, Object>> handleUserNotLoggedIn(UserNotLoggedInException ex) {
        Map<String, Object> body = new HashMap<>();
        body.put("timestamp", Instant.now().toString());
        body.put("status", 401);
        body.put("error", "Unauthorized");
        body.put("message", ex.getMessage());

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(body);
    }

    @ExceptionHandler(TokenExpiredException.class)
    public ResponseEntity<String> handleTokenExpired(TokenExpiredException ex) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Token expired: " + ex.getMessage());
    }

    @ExceptionHandler(InvalidTokenException.class)
    public ResponseEntity<String> handleInvalidToken(InvalidTokenException ex) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid token: " + ex.getMessage());
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<DataResponse> handleResourceNotFoundException(ResourceNotFoundException ex) {
        DataResponse response = DataResponse.builder()
                .statusCode(404)
                .serviceStatus(ServiceResponse.builder()
                        .success(false)
                        .message(ex.getMessage())
                        .build())
                .build();

        return ResponseEntity.status(404).body(response);
    }

    // TODO: Add more handlers for other exceptions later
}
