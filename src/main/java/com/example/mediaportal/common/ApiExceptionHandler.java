package com.example.mediaportal.common;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

@RestControllerAdvice
class ApiExceptionHandler extends ResponseEntityExceptionHandler {
    @ExceptionHandler(NotFoundException.class)
    ResponseEntity<ApiError> notFound(NotFoundException exception) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new ApiError(404, exception.getMessage(), null));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    ResponseEntity<ApiError> invalidContent(IllegalArgumentException exception) {
        return ResponseEntity.badRequest().body(new ApiError(400, exception.getMessage(), null));
    }

    @Override
    protected ResponseEntity<Object> handleExceptionInternal(Exception exception, Object body,
            HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        ApiError error;
        if (exception instanceof MethodArgumentNotValidException invalid) {
            Map<String, String> errors = new LinkedHashMap<>();
            invalid.getBindingResult().getFieldErrors().forEach(field ->
                    errors.putIfAbsent(field.getField(), field.getDefaultMessage()));
            error = new ApiError(status.value(), "Validation failed", errors);
        } else {
            HttpStatus httpStatus = HttpStatus.resolve(status.value());
            String message = httpStatus == null ? "Request failed" : httpStatus.getReasonPhrase();
            if (exception instanceof HttpMessageNotReadableException) {
                message = "Invalid JSON body";
            }
            error = new ApiError(status.value(), message, null);
        }
        return super.handleExceptionInternal(exception, error, headers, status, request);
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    record ApiError(int status, String message, Map<String, String> errors) {}
}
