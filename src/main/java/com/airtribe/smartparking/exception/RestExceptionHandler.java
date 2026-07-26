package com.airtribe.smartparking.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@RestControllerAdvice
public class RestExceptionHandler {

    @ExceptionHandler(ParkingLotFullException.class)
    public ProblemDetail handleParkingLotFull(ParkingLotFullException exception) {
        return buildProblemDetail(HttpStatus.CONFLICT, exception.getMessage());
    }

    @ExceptionHandler(ActiveTicketNotFoundException.class)
    public ProblemDetail handleMissingTicket(ActiveTicketNotFoundException exception) {
        return buildProblemDetail(HttpStatus.NOT_FOUND, exception.getMessage());
    }

    @ExceptionHandler(VehicleAlreadyParkedException.class)
    public ProblemDetail handleVehicleAlreadyParked(VehicleAlreadyParkedException exception) {
        return buildProblemDetail(HttpStatus.CONFLICT, exception.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleValidation(MethodArgumentNotValidException exception) {
        String detail = exception.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .findFirst()
                .orElse("Validation failed");
        return buildProblemDetail(HttpStatus.BAD_REQUEST, detail);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ProblemDetail handleIllegalArgument(IllegalArgumentException exception) {
        return buildProblemDetail(HttpStatus.BAD_REQUEST, exception.getMessage());
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ProblemDetail handleTypeMismatch(MethodArgumentTypeMismatchException exception) {
        String detail = "Invalid value '%s' for '%s'"
                .formatted(exception.getValue(), exception.getName());
        return buildProblemDetail(HttpStatus.BAD_REQUEST, detail);
    }

    private ProblemDetail buildProblemDetail(HttpStatus status, String detail) {
        ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(status, detail);
        problemDetail.setTitle(status.getReasonPhrase());
        return problemDetail;
    }
}