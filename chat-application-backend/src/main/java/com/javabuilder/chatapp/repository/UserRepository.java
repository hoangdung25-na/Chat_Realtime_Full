package com.javabuilder.chatapp.repository;

import com.javabuilder.chatapp.entity.User;
import io.quarkus.hibernate.orm.panache.PanacheQuery;
import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.Optional;

@ApplicationScoped // Tương đương @Repository
public class UserRepository implements PanacheRepositoryBase<User, String> {
    
    public boolean existsByEmail(String email) {
        return count("email", email) > 0;
    }
    
    public Optional<User> findByEmail(String email) {
        return find("email", email).firstResultOptional();
    }
    public PanacheQuery<User> searchUsersExcludingSelf(String keyword, String currentUserId) {
        String query = "FROM User u WHERE (u.username LIKE ?1 OR u.email LIKE ?2) AND u.id != ?3";
        String likeKeyword = "%" + keyword + "%";
        return find(query, likeKeyword, likeKeyword, currentUserId);
    }
}