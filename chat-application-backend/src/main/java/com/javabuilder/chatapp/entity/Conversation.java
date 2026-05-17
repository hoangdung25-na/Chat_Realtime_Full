package com.javabuilder.chatapp.entity;

import com.javabuilder.chatapp.common.ConversationType;
import io.quarkus.hibernate.orm.panache.PanacheEntityBase;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "conversations")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@Builder
public class Conversation extends PanacheEntityBase {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;
    
    private String name;
    
    private String conversationAvatar;
    
    private ConversationType conversationType;
    
    @Column(name = "participant_hash", unique = true)
    private String participantHash;
    
    @OneToMany(mappedBy = "conversation", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Builder.Default
    private List<ConversationParticipant> participants = new ArrayList<>();
    
    @OneToMany(mappedBy = "conversation", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Builder.Default
    private List<ChatMessage> messages = new ArrayList<>();
    
    private LocalDateTime createdAt;
    
    private String lastMessageId;
    
    private String lastMessageContent;
    
    private LocalDateTime lastMessageTime;
    // Helper method để thêm participant vào conversation
    public void addParticipants(User user) {
        this.participants.add(ConversationParticipant.builder()
                .conversation(this)
                .user(user)
                .build());
    }
}