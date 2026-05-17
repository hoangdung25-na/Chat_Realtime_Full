package com.javabuilder.chatapp.controller;

import com.javabuilder.chatapp.dto.request.ChatMessageRequest;
import com.javabuilder.chatapp.dto.response.ApiResponse;
import com.javabuilder.chatapp.dto.response.ChatMessageResponse;
import com.javabuilder.chatapp.dto.response.PageResponse;
import com.javabuilder.chatapp.service.ChatMessageService;
import jakarta.annotation.security.RolesAllowed;
import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import lombok.RequiredArgsConstructor;
import org.eclipse.microprofile.jwt.JsonWebToken;

@Path("/api/v1/chat-messages")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@RequiredArgsConstructor
@RolesAllowed("USER")
public class ChatMessageController {

    private final ChatMessageService chatMessageService;
    private final JsonWebToken jwt; // Lấy Token

    @POST
    public ApiResponse<ChatMessageResponse> sendChatMessage(@Valid ChatMessageRequest request) {
        
        var senderId = jwt.getSubject(); 
        var data = chatMessageService.sendChatMessage(senderId, request);
        
        return ApiResponse.<ChatMessageResponse>builder()
                .code(201) // 201 Created
                .message("Chat message sent successfully")
                .data(data)
                .build();
    }
    @GET
    @Path("/conversations/{conversationId}/messages")
    public ApiResponse<PageResponse<ChatMessageResponse>> getMessages(
            @PathParam("conversationId") String conversationId,
            @QueryParam("page") @DefaultValue("1") int page,
            @QueryParam("size") @DefaultValue("20") int size
    ) {
        // Tầng Controller bây giờ cực kỳ "sạch sẽ", không cần lấy userId ở đây nữa
        // vì Service đã tự động trích xuất từ JWT.
        var data = chatMessageService.getMessagesByConversationId(conversationId, page, size);

        return ApiResponse.<PageResponse<ChatMessageResponse>>builder()
                .code(200)
                .message("Messages retrieved successfully")
                .data(data)
                .build();
    }
}