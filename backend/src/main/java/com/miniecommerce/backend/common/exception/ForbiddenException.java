package com.miniecommerce.backend.common.exception;

// Dùng khi người dùng không có quyền thực hiện thao tác trên tài nguyên.

public class ForbiddenException extends RuntimeException {

    public ForbiddenException(String message) {
        super(message);
    }
}
