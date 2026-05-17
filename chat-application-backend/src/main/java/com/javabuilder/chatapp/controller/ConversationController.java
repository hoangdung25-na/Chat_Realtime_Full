package com.javabuilder.chatapp.controller;

import com.javabuilder.chatapp.dto.request.CreateConversationRequest;
import com.javabuilder.chatapp.dto.response.ApiResponse;
import com.javabuilder.chatapp.dto.response.ConversationDetailResponse;
import com.javabuilder.chatapp.dto.response.CreateConversationResponse;
import com.javabuilder.chatapp.dto.response.PageResponse;
import com.javabuilder.chatapp.service.ConversationService;
import jakarta.annotation.security.RolesAllowed;
import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import lombok.RequiredArgsConstructor;
import org.eclipse.microprofile.jwt.JsonWebToken;

@Path("/api/v1/conversations")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@RequiredArgsConstructor
@RolesAllowed("USER") // Bắt buộc user phải đăng nhập và có role USER mới được gọi API này
public class ConversationController {
    
    private final ConversationService conversationService;
    
    // Inject interface JsonWebToken để lấy thông tin từ chuỗi token
    private final JsonWebToken jwt; 
    
    @POST
    public ApiResponse<CreateConversationResponse> createConversation(@Valid CreateConversationRequest request) {
        
        // Lấy userId từ JWT subject cực kỳ đơn giản
        var creatorId = jwt.getSubject(); 
        
        var data = conversationService.createConversation(creatorId, request);
        
        return ApiResponse.<CreateConversationResponse>builder()
                .code(200) // Trả về mã 200 trực tiếp thay cho HttpStatus
                .message("Conversation created successfully")
                .data(data)
                .build();
    }
    @GET
    @Path("/my-conversation")
    public ApiResponse<PageResponse<ConversationDetailResponse>> getMyConversation(
            @QueryParam("page") @DefaultValue("1") int page,
            @QueryParam("size") @DefaultValue("10") int size) {

        // jwt đã được @Inject từ trước (JsonWebToken)
        String userId = jwt.getSubject();

        var data = conversationService.getMyConversation(userId, page, size);

        return ApiResponse.<PageResponse<ConversationDetailResponse>>builder()
                .code(200)
                .message("My conversation retrieved successfully")
                .data(data)
                .build();
    }
}