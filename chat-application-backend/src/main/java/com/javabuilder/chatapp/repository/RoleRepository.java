package com.javabuilder.chatapp.repository;

import com.javabuilder.chatapp.entity.Role;
import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.Optional;

@ApplicationScoped
public class RoleRepository implements PanacheRepositoryBase<Role, String> {
    
    public Optional<Role> findByName(String name) {
        return find("name", name).firstResultOptional();
    }
}