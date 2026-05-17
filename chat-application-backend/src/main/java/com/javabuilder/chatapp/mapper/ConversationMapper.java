package com.javabuilder.chatapp.mapper;

import com.javabuilder.chatapp.common.ConversationType;
import com.javabuilder.chatapp.dto.response.ConversationDetailResponse;
import com.javabuilder.chatapp.dto.response.CreateConversationResponse;
import com.javabuilder.chatapp.dto.response.ParticipantResponse;
import com.javabuilder.chatapp.entity.Conversation;
import com.javabuilder.chatapp.service.UserSessionService;
import jakarta.enterprise.context.ApplicationScoped;
import lombok.RequiredArgsConstructor;

import java.time.Duration;
import java.time.Instant;

@ApplicationScoped
@RequiredArgsConstructor
public class ConversationMapper {

    private final UserSessionService userSessionService;
    
    public CreateConversationResponse toConversationResponse(String creatorId, Conversation conversation) {
        ConversationType conversationType = conversation.getConversationType();
        
        CreateConversationResponse response = CreateConversationResponse.builder()
                .id(conversation.getId())
                .conversationType(conversationType)
                .participantInfo(conversation.getParticipants().stream()
                        .map(participants -> ParticipantResponse.builder()
                                .userId(participants.getUser().getId())
                                .username(participants.getUser().getUsername())
                                .build())
                        .toList())
                .createdAt(conversation.getCreatedAt())
                .build();
        
        if (conversationType == ConversationType.PRIVATE) {
            conversation.getParticipants()
                    .stream()
                    .filter(participants -> !participants.getUser().getId().equals(creatorId))
                    .findFirst()
                    .ifPresent(participantInfo -> response.setName(participantInfo.getUser().getUsername()));
        } else {
            response.setName(conversation.getName());
            response.setConversationAvatar(conversation.getConversationAvatar());
        }
        
        return response;
    }

    public ConversationDetailResponse toConversationDetailResponse(String creatorId, Conversation conversation) {
        ConversationType conversationType = conversation.getConversationType();

        ConversationDetailResponse response = ConversationDetailResponse.builder()
                .id(conversation.getId())
                .conversationType(conversationType)
                .participantInfo(conversation.getParticipants().stream()
                        .map(participants -> ParticipantResponse.builder()
                                .userId(participants.getUser().getId())
                                .username(participants.getUser().getUsername())
                                .build())
                        .toList())
                .lastMessageId(conversation.getLastMessageId())
                .lastMessageContent(conversation.getLastMessageContent())
                .lastMessageTime(conversation.getLastMessageTime())
                .createdAt(conversation.getCreatedAt())
                .build();

        String name = resolveConversationName(creatorId, conversation);
        response.setName(name);

        // LOGIC CHECK ONLINE/OFFLINE
        if (conversationType == ConversationType.PRIVATE) {
            conversation.getParticipants().stream()
                    .filter(p -> !p.getUser().getId().equals(creatorId))
                    .findFirst()
                    .ifPresent(p -> {
                        String otherUserId = p.getUser().getId();
                        boolean isOnline = userSessionService.isOnline(otherUserId);
                        String lastOnlineAt = userSessionService.getPresence(otherUserId)
                                .map(presence -> formatLastOnlineAt(presence.getLastOnlineAt()))
                                .orElse(null);

                        response.setIsOnline(isOnline);
                        response.setLastOnlineAt(lastOnlineAt);
                    });
        } else {
            // Group chat: Chỉ cần 1 người online là sáng đèn
            boolean anyOnline = conversation.getParticipants().stream()
                    .filter(p -> !p.getUser().getId().equals(creatorId))
                    .anyMatch(p -> userSessionService.isOnline(p.getUser().getId()));

            response.setIsOnline(anyOnline);
        }

        if (conversation.getConversationType() != ConversationType.PRIVATE) {
            response.setConversationAvatar(conversation.getConversationAvatar());
        }

        return response;
    }

    private String resolveConversationName(String creatorId, Conversation conversation) {
        if (conversation.getConversationType() == ConversationType.PRIVATE) {
            return conversation.getParticipants()
                    .stream()
                    .filter(p -> !p.getUser().getId().equals(creatorId)) 
                    .findFirst()
                    .map(p -> p.getUser().getUsername()) 
                    .orElse(null);
        }
        return conversation.getName(); 
    }

    private String formatLastOnlineAt(Instant lastOnlineAt) {
        if (lastOnlineAt == null) return null;

        long minutes = Duration.between(lastOnlineAt, Instant.now()).toMinutes();

        if (minutes < 1)    return "Vừa hoạt động xong";
        if (minutes < 60)   return "Hoạt động " + minutes + " phút trước";
        if (minutes < 1440) return "Hoạt động " + (minutes / 60) + " giờ trước";
        return "Hoạt động " + (minutes / 1440) + " ngày trước";
    }
}