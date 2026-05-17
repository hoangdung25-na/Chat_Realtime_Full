package com.javabuilder.chatapp.exception;

import jakarta.ws.rs.core.Response.Status;
import lombok.Getter;

@Getter
public enum ErrorCode {
    PARTICIPANT_NOT_FOUND(404, "One or more participants not found", Status.NOT_FOUND),
    INVALID_PARTICIPANT_COUNT(400, "Private conversation requires exactly 2 participants", Status.BAD_REQUEST),
    CONVERSATION_NAME_REQUIRED(400, "Conversation name is required", Status.BAD_REQUEST),
    GROUP_CONVERSATION_MINIMUM_THREE_PARTICIPANTS(400, "A group conversation must have at least three participants", Status.BAD_REQUEST),
    INTERNAL_SERVER_ERROR(500, "Unknown Exception", Status.INTERNAL_SERVER_ERROR),
    FORBIDDEN(403, "Access denied", Status.FORBIDDEN),
    UNAUTHORIZED(401, "Authentication is required", Status.UNAUTHORIZED),
    USER_EXISTED(400, "User already existed", Status.BAD_REQUEST),
    NOT_CONVERSATION_MEMBER(403, "You are not a member of this conversation", Status.FORBIDDEN),
    USER_NOT_FOUND(404, "User not found", Status.NOT_FOUND);
    
    private final int code;
    private final String message;
    private final Status httpStatus;
    
    ErrorCode(int code, String message, Status httpStatus) {
        this.code = code;
        this.message = message;
        this.httpStatus = httpStatus;
    }
}