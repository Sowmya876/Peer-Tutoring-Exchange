package edu.sst.peertutoringexchange.exception;

import edu.sst.peertutoringexchange.dto.ErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import java.util.LinkedHashMap;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.ServletRequestBindingException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;

@Order(Ordered.HIGHEST_PRECEDENCE)
@RestControllerAdvice(basePackages = "edu.sst.peertutoringexchange")
public class GlobalExceptionHandler {
    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(TutorProfileNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleTutorProfileNotFound(
            TutorProfileNotFoundException exception, HttpServletRequest request) {
        return response(HttpStatus.NOT_FOUND, exception.getMessage(), request, Map.of());
    }

    @ExceptionHandler(TutoringOfferNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleTutoringOfferNotFound(
            TutoringOfferNotFoundException exception, HttpServletRequest request) {
        return response(HttpStatus.NOT_FOUND, exception.getMessage(), request, Map.of());
    }

    @ExceptionHandler(DuplicateTutorProfileEmailException.class)
    public ResponseEntity<ErrorResponse> handleDuplicateTutorProfileEmail(
            DuplicateTutorProfileEmailException exception, HttpServletRequest request) {
        return response(HttpStatus.CONFLICT, exception.getMessage(), request, Map.of());
    }

    @ExceptionHandler(InvalidRequestException.class)
    public ResponseEntity<ErrorResponse> handleInvalidRequest(
            InvalidRequestException exception, HttpServletRequest request) {
        return response(HttpStatus.BAD_REQUEST, exception.getMessage(), request, Map.of());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleBodyValidation(
            MethodArgumentNotValidException exception, HttpServletRequest request) {
        Map<String, String> errors = new LinkedHashMap<>();
        for (FieldError error : exception.getBindingResult().getFieldErrors()) {
            errors.put(normalizePatchField(error.getField()), error.getDefaultMessage());
        }
        return response(HttpStatus.BAD_REQUEST, "Request validation failed.", request, errors);
    }

    @ExceptionHandler({ConstraintViolationException.class, HandlerMethodValidationException.class})
    public ResponseEntity<ErrorResponse> handleParameterValidation(
            Exception exception, HttpServletRequest request) {
        Map<String, String> errors = new LinkedHashMap<>();
        if (exception instanceof ConstraintViolationException constraintException) {
            constraintException.getConstraintViolations().forEach(violation -> {
                String path = violation.getPropertyPath().toString();
                String key = path.substring(path.lastIndexOf('.') + 1);
                errors.put(key, violation.getMessage());
            });
        } else if (exception instanceof HandlerMethodValidationException methodException) {
            methodException.getParameterValidationResults().forEach(result -> {
                String key = result.getMethodParameter().getParameterName();
                if (key == null) key = "request";
                for (var error : result.getResolvableErrors()) {
                    errors.put(key, error.getDefaultMessage() == null ? "Invalid value." : error.getDefaultMessage());
                }
            });
        }
        return response(HttpStatus.BAD_REQUEST, "Request validation failed.", request, errors);
    }

    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class,
            MissingServletRequestParameterException.class, ServletRequestBindingException.class})
    public ResponseEntity<ErrorResponse> handleMalformedRequest(
            Exception exception, HttpServletRequest request) {
        Map<String, String> errors = new LinkedHashMap<>();
        if (exception instanceof MethodArgumentTypeMismatchException mismatch) {
            errors.put(mismatch.getName(), "Value has the wrong type.");
        } else if (exception instanceof MissingServletRequestParameterException missing) {
            errors.put(missing.getParameterName(), "This parameter is required.");
        }
        return response(HttpStatus.BAD_REQUEST, "Malformed or incomplete request.", request, errors);
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ErrorResponse> handleMethodNotAllowed(
            HttpRequestMethodNotSupportedException exception, HttpServletRequest request) {
        return response(HttpStatus.METHOD_NOT_ALLOWED, "HTTP method is not supported for this path.", request, Map.of());
    }

    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<ErrorResponse> handleUnsupportedMediaType(
            HttpMediaTypeNotSupportedException exception, HttpServletRequest request) {
        return response(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "Content type is not supported.", request, Map.of());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> catchAll(Exception exception, HttpServletRequest request) {
        log.error("Unexpected error while processing {} {}", request.getMethod(), request.getRequestURI(), exception);
        return response(HttpStatus.INTERNAL_SERVER_ERROR, "Internal server error", request, Map.of());
    }

    private ResponseEntity<ErrorResponse> response(
            HttpStatus status, String message, HttpServletRequest request, Map<String, String> errors) {
        return ResponseEntity.status(status)
                .body(new ErrorResponse(status.value(), message, request.getRequestURI(), errors));
    }

    private String normalizePatchField(String field) {
        return field.endsWith("Valid") ? field.substring(0, field.length() - "Valid".length()) : field;
    }
}
