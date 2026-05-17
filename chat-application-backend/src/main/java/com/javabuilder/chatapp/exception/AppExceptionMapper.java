package com.javabuilder.chatapp.exception;

import com.javabuilder.chatapp.dto.response.ApiResponse;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider // Tương đương @RestControllerAdvice của Spring
public class AppExceptionMapper implements ExceptionMapper<AppException> {

    @Override
    public Response toResponse(AppException exception) {
        ErrorCode errorCode = exception.getErrorCode();
        
        ApiResponse<Void> apiResponse = ApiResponse.<Void>builder()
                .code(errorCode.getCode())
                .message(errorCode.getMessage())
                .build();

        return Response.status(errorCode.getHttpStatus())
                .entity(apiResponse)
                .build();
    }
}