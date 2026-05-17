package com.javabuilder.chatapp.entity;

import lombok.*;
import java.time.LocalDateTime;

// ❌ KHÔNG dùng @Entity, @Table, hay extends PanacheEntityBase nữa!
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MessageMedia {
    
    private String fileName;
    
    private String thumbnailUrl;
    
    private String fileType;
    
    @Builder.Default
    private LocalDateTime uploadedAt = LocalDateTime.now();
}