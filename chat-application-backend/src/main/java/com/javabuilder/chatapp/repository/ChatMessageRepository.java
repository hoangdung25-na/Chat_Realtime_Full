package com.javabuilder.chatapp.repository;

import com.javabuilder.chatapp.entity.ChatMessage;
import io.quarkus.hibernate.orm.panache.PanacheQuery;
import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class ChatMessageRepository implements PanacheRepositoryBase<ChatMessage, String> {
    public PanacheQuery<ChatMessage> findByConversationId(String conversationId) {
        // Sử dụng JOIN FETCH cho sender để tránh N+1 Query.
        // Cột mediaFiles là JSON nên Hibernate sẽ tự động map, không cần fetch.
        // ORDER BY sentAt DESC để đưa tin nhắn mới nhất lên đầu.
        String query = "SELECT c FROM ChatMessage c " +
                "JOIN FETCH c.sender " +
                "WHERE c.conversation.id = ?1 " +
                "ORDER BY c.sentAt DESC";

        return find(query, conversationId);
    }
}