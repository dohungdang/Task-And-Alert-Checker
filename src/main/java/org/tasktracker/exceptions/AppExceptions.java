package org.tasktracker.exceptions;

public class AppExceptions {
//    Error 404 Dữ liệu đã tồn tại
    public static class ResourceAlreadyExistException extends RuntimeException {
        public ResourceAlreadyExistException(String message) {
            super(message);
        }
    }
//    Error 403 Dữ liệu không tìm thấy
    public static class ResourceNotFoundException extends RuntimeException {
        public ResourceNotFoundException(String message) {
            super(message);
        }
    }
//    Lỗi 400 Dữ liệu gửi lên sai quy tắc / Lỗi nghiệp vụ
    public static class BadRequestException extends RuntimeException {
        public BadRequestException(String message) {
            super(message);
        }
    }
//    Lỗi 401 Chưa đăng nhập / Token không hợp lệ
    public static class AccessDeniedException extends RuntimeException {
        public AccessDeniedException(String message) {
            super(message);
        }
    }
}
