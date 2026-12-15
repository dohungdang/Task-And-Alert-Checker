package org.tasktracker.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<Map<String, String>> handleBadCredential(BadCredentialsException exception){
        Map<String, String> response = new HashMap<>();
        response.put("error", "Unauthorized");
        response.put("message", exception.getMessage());
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
    }
    @ExceptionHandler(AppExceptions.ResourceAlreadyExistException.class)
    public ResponseEntity<Map<String, String>> handleResourceAlreadyExist(AppExceptions.ResourceAlreadyExistException exception){
        Map<String, String> response = new HashMap<>();
        response.put("error", "Conflict");
        response.put("message", exception.getMessage());
        return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
    }
    // Xử lý lỗi 404 - Không tìm thấy dữ liệu
    @ExceptionHandler(AppExceptions.ResourceNotFoundException.class)
    public ResponseEntity<Map<String, String>> handleResourceNotFound(AppExceptions.ResourceNotFoundException exception){
        Map<String, String> response = new HashMap<>();
        response.put("error", "Not Found");
        response.put("message", exception.getMessage());
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
    }

    // Xử lý lỗi 403 - Không có quyền truy cập
    @ExceptionHandler(AppExceptions.AccessDeniedException.class)
    public ResponseEntity<Map<String, String>> handleAccessDenied(AppExceptions.AccessDeniedException exception){
        Map<String, String> response = new HashMap<>();
        response.put("error", "Forbidden");
        response.put("message", exception.getMessage());
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);
    }

    // 3. Xử lý lỗi 400 - Dữ liệu gửi lên sai quy tắc nghiệp vụ
    @ExceptionHandler(AppExceptions.BadRequestException.class)
    public ResponseEntity<Map<String, String>> handleBadRequest(AppExceptions.BadRequestException exception){
        Map<String, String> response = new HashMap<>();
        response.put("error", "Bad Request");
        response.put("message", exception.getMessage());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidationExceptions(MethodArgumentNotValidException exception) {
        Map<String, String> fieldErrors = new HashMap<>();
        for (FieldError error : exception.getBindingResult().getFieldErrors()) {
            fieldErrors.put(error.getField(), error.getDefaultMessage());
        }
        Map<String, Object> response = new HashMap<>();
        response.put("error", "Bad Request");
        response.put("message", "Dữ liệu đầu vào không hợp lệ");
        response.put("errors", fieldErrors);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<Map<String, String>> handleSpringAccessDenied(AccessDeniedException exception) {
        Map<String, String> response = new HashMap<>();
        response.put("error", "Forbidden");
        response.put("message", exception.getMessage());
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);
    }
}
