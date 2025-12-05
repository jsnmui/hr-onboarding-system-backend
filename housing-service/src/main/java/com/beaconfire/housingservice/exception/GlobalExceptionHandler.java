package com.beaconfire.housingservice.exception;

import com.beaconfire.housingservice.dto.common.DataResponse;
import com.beaconfire.housingservice.response.ServiceResponse;
import org.springframework.http.*;
import org.springframework.validation.ObjectError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {

  @ExceptionHandler({
    ReportNotFoundException.class,
    CommentNotFoundException.class,
    HouseNotFoundException.class,
    FacilityNotFoundException.class,
    EmployeeNotFoundException.class,
    RoleNotFoundException.class,
    LandlordNotFoundException.class
  })
  public ResponseEntity<DataResponse> handleNotFoundException(RuntimeException ex) {
    return handleCommonExceptions(ex, HttpStatus.NOT_FOUND);
  }

  @ExceptionHandler({NoCommentPermissionException.class, UnauthorizedException.class})
  public ResponseEntity<DataResponse> handleForbiddenException(RuntimeException ex) {
    return handleCommonExceptions(ex, HttpStatus.FORBIDDEN);
  }

  @ExceptionHandler({UserNotLoggedInException.class})
  public ResponseEntity<DataResponse> handleUnauthorizedException(RuntimeException ex) {
    return handleCommonExceptions(ex, HttpStatus.UNAUTHORIZED);
  }

  @ExceptionHandler({InvalidReportStatusException.class})
  public ResponseEntity<DataResponse> handleNotAcceptableException(RuntimeException ex) {
    return handleCommonExceptions(ex, HttpStatus.NOT_ACCEPTABLE);
  }

  private ResponseEntity<DataResponse> handleCommonExceptions(Exception ex, HttpStatus statusCode) {
    DataResponse body =
        DataResponse.builder()
            .statusCode(statusCode.value())
            .serviceStatus(new ServiceResponse(false, ex.getMessage()))
            .build();
    return ResponseEntity.status(statusCode).body(body);
  }

  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ResponseEntity<DataResponse> handleValidationExceptions(
      MethodArgumentNotValidException ex) {
    String allMessages =
        ex.getBindingResult().getAllErrors().stream()
            .map(ObjectError::getDefaultMessage)
            .collect(Collectors.joining("; "));

    DataResponse body =
        DataResponse.builder()
            .statusCode(403)
            .serviceStatus(new ServiceResponse(false, allMessages))
            .build();
    return ResponseEntity.status(403).body(body);
  }
}
