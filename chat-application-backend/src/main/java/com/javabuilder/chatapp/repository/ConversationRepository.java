package com.javabuilder.chatapp.repository;

import com.javabuilder.chatapp.entity.Conversation;
import io.quarkus.hibernate.orm.panache.PanacheQuery;
import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class ConversationRepository implements PanacheRepositoryBase<Conversation, String> {
    
    public Optional<Conversation> findByParticipantHash(String participantHash) {
        String query = "SELECT c FROM Conversation c " +
                       "LEFT JOIN FETCH c.participants p " +
                       "LEFT JOIN FETCH p.user " +
                       "WHERE c.participantHash = ?1";
                       
        return find(query, participantHash).firstResultOptional();
    }

    // BƯỚC 1: Lấy danh sách conversation có phân trang (ĐÃ XÓA JOIN FETCH)
    public PanacheQuery<Conversation> findAllByUserId(String userId) {
        String query = "SELECT DISTINCT c FROM Conversation c " +
                "JOIN c.participants p " + 
                "WHERE p.user.id = ?1 " +
                "ORDER BY c.lastMessageTime DESC NULLS LAST";

        return find(query, userId);
    }

    // BƯỚC 2: Thêm hàm mới để fetch chi tiết dữ liệu từ danh sách ID
    public List<Conversation> findByIdInWithParticipants(List<String> conversationIds) {
        String query = "SELECT DISTINCT c FROM Conversation c " +
                "LEFT JOIN FETCH c.participants p " +
                "LEFT JOIN FETCH p.user " +
                "WHERE c.id IN ?1 " +
                "ORDER BY c.lastMessageTime DESC NULLS LAST"; // Giữ nguyên thứ tự sắp xếp
                
        return find(query, conversationIds).list();
    }

    public Optional<Conversation> findByIdAndMember(String conversationId, String userId) {
        String query = "SELECT c FROM Conversation c " +
                "WHERE c.id = ?1 AND EXISTS (SELECT p FROM c.participants p WHERE p.user.id = ?2)";
        return find(query, conversationId, userId).firstResultOptional();
    }
}