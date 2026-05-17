package com.javabuilder.chatapp.exception;

import com.javabuilder.chatapp.dto.response.ApiResponse;
import io.quarkus.security.ForbiddenException;
import io.quarkus.security.UnauthorizedException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public class SecurityExceptionMapper implements ExceptionMapper<SecurityException> {

    @Override
    public Response toResponse(SecurityException exception) {
        
        // Xác định lỗi là 403 (Forbidden) hay 401 (Unauthorized)
        ErrorCode errorCode = exception instanceof ForbiddenException ? 
                ErrorCode.FORBIDDEN : ErrorCode.UNAUTHORIZED;

        // Dùng luôn ApiResponse có sẵn của bạn
        ApiResponse<Void> apiResponse = ApiResponse.<Void>builder()
                .code(errorCode.getCode())
                .message(errorCode.getMessage())
                .build();

        return Response.status(errorCode.getHttpStatus())
                .entity(apiResponse)
                .build();
    }
}