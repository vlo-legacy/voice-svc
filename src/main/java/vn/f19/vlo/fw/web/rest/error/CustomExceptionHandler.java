package vn.f19.vlo.fw.web.rest.error;

import jakarta.validation.ValidationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.reactive.result.method.annotation.ResponseEntityExceptionHandler;
import vn.f19.vlo.fw.web.rest.base.BaseResponse;

import java.util.stream.Collectors;

@ControllerAdvice
@Order(Ordered.HIGHEST_PRECEDENCE)
@Slf4j
public class CustomExceptionHandler extends ResponseEntityExceptionHandler {

    @ExceptionHandler(BadRequestException.class)
    public final ResponseEntity<BaseResponse<?>> handleBadRequestException(BadRequestException ex, WebRequest request) {
        log.error(ex.getMessage());
        return ResponseEntity.badRequest().body(BaseResponse.badRequest(null, ex.getMessage()));
    }

    @ExceptionHandler(NotFoundException.class)
    public final ResponseEntity<BaseResponse<?>> handleNotFoundException(NotFoundException ex, WebRequest request) {
        log.error(ex.getMessage());
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(BaseResponse.badRequest(null, ex.getMessage()));
    }

    @ExceptionHandler(ValidationException.class)
    public final ResponseEntity<BaseResponse<?>> handleValidationException(ValidationException ex, WebRequest request) {
        log.error(ex.getMessage());
        return ResponseEntity.badRequest().body(BaseResponse.badRequest(null, ex.getMessage()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public final ResponseEntity<BaseResponse<?>> handleMethodArgumentNotValidException(MethodArgumentNotValidException ex, WebRequest request) {
        log.error(ex.getMessage());
        String errorMessage = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .collect(Collectors.joining("|"));
        return ResponseEntity.badRequest().body(BaseResponse.badRequest(null, errorMessage));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<BaseResponse<?>> handleGlobalException(Exception ex, WebRequest request) {
        log.error(ex.getMessage());
        return ResponseEntity.internalServerError()
                .body(BaseResponse.internalServerError(null, ex.getMessage()));
    }
}
