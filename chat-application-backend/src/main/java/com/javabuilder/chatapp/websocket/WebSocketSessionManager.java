package com.javabuilder.chatapp.websocket;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.quarkus.websockets.next.WebSocketConnection;
import jakarta.enterprise.context.ApplicationScoped;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

@ApplicationScoped
@RequiredArgsConstructor
@Slf4j
public class WebSocketSessionManager {
    
    // Map lưu userId -> Danh sách các kết nối (Vì 1 user có thể mở app trên nhiều tab/thiết bị)
    private final ConcurrentHashMap<String, List<WebSocketConnection>> userSessions = new ConcurrentHashMap<>();
    private final ObjectMapper objectMapper;

    // Lưu kết nối khi xác thực thành công
    public void addSession(String userId, WebSocketConnection connection) {
        userSessions.computeIfAbsent(userId, k -> new CopyOnWriteArrayList<>()).add(connection);
    }

    // Xóa kết nối khi ngắt
    public void removeSession(String connectionId) {
        userSessions.values().forEach(list -> list.removeIf(conn -> conn.id().equals(connectionId)));
    }

    // Gửi tin nhắn cho 1 user cụ thể (Thay thế SimpMessagingTemplate)
    public void sendToUser(String userId, Object payload) {
        List<WebSocketConnection> connections = userSessions.get(userId);
        if (connections != null && !connections.isEmpty()) {
            try {
                // Parse object DTO thành chuỗi JSON
                String jsonMessage = objectMapper.writeValueAsString(payload);
                // Bắn xuống tất cả các thiết bị/tab của user này
                for (WebSocketConnection conn : connections) {
                    conn.sendTextAndAwait(jsonMessage);
                }
            } catch (Exception e) {
                log.error("Failed to send message to user {}", userId, e);
            }
        }
    }
}