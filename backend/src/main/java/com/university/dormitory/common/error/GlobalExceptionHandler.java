package com.university.dormitory.common.error;

import com.university.dormitory.common.api.ApiResponse;
import com.university.dormitory.common.security.TraceContext;
import jakarta.validation.ConstraintViolationException;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.BindException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

@RestControllerAdvice
public class GlobalExceptionHandler {
    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);
    private final TraceContext traceContext;

    public GlobalExceptionHandler(TraceContext traceContext) {
        this.traceContext = traceContext;
    }

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ApiResponse<Void>> handleBusiness(BusinessException exception) {
        ErrorCode code = exception.getErrorCode();
        return error(code.status(), code.name(), exception.getMessage());
    }

    @ExceptionHandler({MethodArgumentNotValidException.class, BindException.class})
    public ResponseEntity<ApiResponse<Void>> handleBinding(Exception exception) {
        String message;
        if (exception instanceof MethodArgumentNotValidException validation) {
            message = validation.getBindingResult().getFieldErrors().stream()
                    .map(error -> error.getDefaultMessage() == null ? "字段值不合法" : error.getDefaultMessage())
                    .distinct().collect(Collectors.joining("；"));
        } else {
            BindException binding = (BindException) exception;
            message = binding.getBindingResult().getFieldErrors().stream()
                    .map(error -> error.getDefaultMessage() == null ? "字段值不合法" : error.getDefaultMessage())
                    .distinct().collect(Collectors.joining("；"));
        }
        return error(HttpStatus.BAD_REQUEST, ErrorCode.COMMON_40001.name(), message);
    }

    @ExceptionHandler({ConstraintViolationException.class, HttpMessageNotReadableException.class,
            IllegalArgumentException.class})
    public ResponseEntity<ApiResponse<Void>> handleBadRequest(Exception exception) {
        String message = exception instanceof ConstraintViolationException
                ? exception.getMessage() : ErrorCode.COMMON_40001.message();
        return error(HttpStatus.BAD_REQUEST, ErrorCode.COMMON_40001.name(), message);
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ApiResponse<Void>> handleAuthentication(AuthenticationException exception) {
        return error(HttpStatus.UNAUTHORIZED, ErrorCode.AUTH_40102.name(), ErrorCode.AUTH_40102.message());
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiResponse<Void>> handleAccessDenied(AccessDeniedException exception) {
        return error(HttpStatus.FORBIDDEN, ErrorCode.AUTH_40301.name(), ErrorCode.AUTH_40301.message());
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<ApiResponse<Void>> handleFileSize(MaxUploadSizeExceededException exception) {
        return error(HttpStatus.PAYLOAD_TOO_LARGE, ErrorCode.FILE_41301.name(), ErrorCode.FILE_41301.message());
    }

    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<ApiResponse<Void>> handleMediaType(HttpMediaTypeNotSupportedException exception) {
        return error(HttpStatus.UNSUPPORTED_MEDIA_TYPE, ErrorCode.FILE_41501.name(), ErrorCode.FILE_41501.message());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Void>> handleUnexpected(Exception exception) {
        log.error("unexpected request failure, traceId={}", traceContext.traceId(), exception);
        return error(HttpStatus.INTERNAL_SERVER_ERROR, ErrorCode.COMMON_50001.name(),
                ErrorCode.COMMON_50001.message());
    }

    private ResponseEntity<ApiResponse<Void>> error(HttpStatus status, String code, String message) {
        return ResponseEntity.status(status).body(ApiResponse.error(code, message, traceContext.traceId()));
    }
}
