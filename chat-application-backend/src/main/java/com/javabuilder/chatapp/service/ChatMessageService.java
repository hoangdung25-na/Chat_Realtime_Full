package com.javabuilder.chatapp.service;

import com.javabuilder.chatapp.dto.request.ChatMessageRequest;
import com.javabuilder.chatapp.dto.response.ChatMessageResponse;
import com.javabuilder.chatapp.dto.response.MessageMediaResponse;
import com.javabuilder.chatapp.dto.response.PageResponse;
import com.javabuilder.chatapp.entity.ChatMessage;
import com.javabuilder.chatapp.entity.Conversation;
import com.javabuilder.chatapp.entity.MessageMedia;
import com.javabuilder.chatapp.entity.User;
import com.javabuilder.chatapp.exception.AppException;
import com.javabuilder.chatapp.exception.ErrorCode;
import com.javabuilder.chatapp.repository.ChatMessageRepository;
import com.javabuilder.chatapp.repository.ConversationRepository;
import com.javabuilder.chatapp.repository.UserRepository;
import com.javabuilder.chatapp.websocket.WebSocketSessionManager; // Bắt buộc Import
import io.quarkus.panache.common.Page;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.eclipse.microprofile.jwt.JsonWebToken;

import java.util.List;

@ApplicationScoped
@RequiredArgsConstructor
public class ChatMessageService {

    private final ChatMessageRepository chatMessageRepository;
    private final ConversationRepository conversationRepository;
    private final UserRepository userRepository;
    
    // Đã dời jwt lên đây để Lombok Inject đúng cách
    private final JsonWebToken jwt;
    
    // THÊM: Inject Session Manager để bắn thông báo Real-time
    private final WebSocketSessionManager sessionManager;

    @Transactional
    public ChatMessageResponse sendChatMessage(String senderId, ChatMessageRequest request) {
        // 1. Validate sender
        User sender = userRepository.findByIdOptional(senderId)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));

        // 2. Validate conversation và member
        Conversation conversation = conversationRepository.findByIdAndMember(request.conversationId(), senderId)
                .orElseThrow(() -> new AppException(ErrorCode.NOT_CONVERSATION_MEMBER));

        // 3. Map danh sách media files
        List<MessageMedia> media = request.messageMedia() != null && !request.messageMedia().isEmpty() ?
                request.messageMedia().stream()
                .map(messageMedia -> MessageMedia.builder()
                        .fileName(messageMedia.fileName())
                        .fileType(messageMedia.fileType())
                        .thumbnailUrl(messageMedia.thumbnailUrl())
                        .build())
                .toList() : List.of();

        // 4. Tạo entity
        ChatMessage message = ChatMessage.builder()
                .conversation(conversation)
                .sender(sender)
                .content(request.content())
                .messageType(request.messageType())
                .mediaFiles(media)
                .build();

        // 5. Lưu vào Database
        chatMessageRepository.persist(message);

        // 6. Update last message của conversation
        conversation.setLastMessageId(message.getId());
        conversation.setLastMessageContent(message.getContent());
        conversation.setLastMessageTime(message.getSentAt());

        // 7. Map sang Response
        ChatMessageResponse response = ChatMessageResponse.builder()
                .id(message.getId())
                .tempId(request.tempId())
                .conversationId(conversation.getId())
                .conversationAvatar(conversation.getConversationAvatar())
                .senderId(sender.getId())
                .senderName(sender.getUsername())
                .content(message.getContent())
                .messageType(message.getMessageType())
                .messageMedia(message.getMediaFiles().stream()
                        .map(messageMedia -> MessageMediaResponse.builder()
                                .fileName(messageMedia.getFileName())
                                .fileType(messageMedia.getFileType())
                                .thumbnailUrl(messageMedia.getThumbnailUrl())
                                .uploadedAt(messageMedia.getUploadedAt())
                                .build())
                        .toList())
                .createdAt(message.getSentAt())
                .build();

        // ========== BƯỚC 8: Broadcast qua WebSocket cho recipients ==========
        // Lấy danh sách ID những người nhận (Loại bỏ người gửi)
        List<String> recipientIds = conversation.getParticipants()
                .stream()
                .filter(participant -> !participant.getUser().getId().equals(senderId))
                .map(participant -> participant.getUser().getId())
                .toList();

        // Gửi tin nhắn real-time cho từng người
        recipientIds.forEach(recipientId -> {
            sessionManager.sendToUser(recipientId, response);
        });

        return response;
    }

    public PageResponse<ChatMessageResponse> getMessagesByConversationId(String conversationId, int page, int size) {

        String userId = jwt.getSubject();
        if (userId == null) {
            throw new AppException(ErrorCode.UNAUTHORIZED);
        }

        Conversation conversation = conversationRepository.findByIdAndMember(conversationId, userId)
                .orElseThrow(() -> new AppException(ErrorCode.NOT_CONVERSATION_MEMBER));

        var query = chatMessageRepository.findByConversationId(conversationId);
        query.page(Page.of(page - 1, size));

        List<ChatMessageResponse> responses = query.list().stream()
                .map(message -> ChatMessageResponse.builder()
                        .id(message.getId())
                        .conversationId(conversation.getId())
                        .conversationAvatar(conversation.getConversationAvatar())
                        .senderId(message.getSender().getId())
                        .senderName(message.getSender().getUsername())
                        .content(message.getContent())
                        .messageType(message.getMessageType())
                        .messageMedia(message.getMediaFiles().stream()
                                .map(messageMedia -> MessageMediaResponse.builder()
                                        .fileName(messageMedia.getFileName())
                                        .fileType(messageMedia.getFileType())
                                        .thumbnailUrl(messageMedia.getThumbnailUrl())
                                        .uploadedAt(messageMedia.getUploadedAt())
                                        .build())
                                .toList())
                        .createdAt(message.getSentAt())
                        .build())
                .toList();

        return PageResponse.<ChatMessageResponse>builder()
                .currentPage(page)
                .pageSize(size)
                .totalPages(query.pageCount())
                .totalElements(query.count())
                .content(responses)
                .build();
    }
}