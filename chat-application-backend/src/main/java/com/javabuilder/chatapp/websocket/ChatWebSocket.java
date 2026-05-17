package com.javabuilder.chatapp.websocket;

import com.javabuilder.chatapp.service.UserSessionService; // Bắt buộc import
import io.quarkus.websockets.next.OnClose;
import io.quarkus.websockets.next.OnOpen;
import io.quarkus.websockets.next.OnTextMessage;
import io.quarkus.websockets.next.WebSocket;
import io.quarkus.websockets.next.WebSocketConnection;
import io.smallrye.jwt.auth.principal.JWTParser;
import io.smallrye.jwt.auth.principal.ParseException;
import org.eclipse.microprofile.jwt.JsonWebToken;
import org.jboss.logging.Logger;
import jakarta.inject.Inject;

import java.util.concurrent.ConcurrentHashMap;

@WebSocket(path = "/ws")
public class ChatWebSocket {

    private static final Logger LOG = Logger.getLogger(ChatWebSocket.class);
    
    // Bản đồ lưu trữ connectionId -> userId để check quyền tại class này
    private final ConcurrentHashMap<String, String> activeSessions = new ConcurrentHashMap<>();

    @Inject
    JWTParser jwtParser;

    // Quản lý việc gửi tin nhắn qua WebSocket
    @Inject
    WebSocketSessionManager sessionManager;

    // THÊM MỚI: Inject Service quản lý Session bằng Redis
    @Inject
    UserSessionService userSessionService;

    @OnOpen
    public void onOpen(WebSocketConnection connection) {
        LOG.info("🔵 Client connected: " + connection.id() + ". Waiting for authentication...");
    }

    @OnTextMessage
    public void onMessage(String message, WebSocketConnection connection) {
        String connectionId = connection.id();

        // 1. BƯỚC XÁC THỰC
        if (message.startsWith("AUTH:")) {
            String token = message.substring(5).trim();
            try {
                // Giải mã và validate token
                JsonWebToken jwt = jwtParser.parse(token);
                String userId = jwt.getSubject();
                
                // Lưu tại class này để chặn các tin nhắn rác
                activeSessions.put(connectionId, userId);
                
                // Đăng ký session vào Manager để Service có thể gọi và gửi tin nhắn
                sessionManager.addSession(userId, connection);
                
                // THÊM MỚI: Lưu session vào Redis để bật đèn Xanh (Online)
                userSessionService.saveSession(userId, connectionId);
                
                LOG.info("✅ Authenticated success - userId: " + userId);
                connection.sendTextAndAwait("SERVER_MSG: Authentication successful!");
            } catch (ParseException e) {
                LOG.warn("🔴 Invalid JWT: " + e.getMessage());
                connection.sendTextAndAwait("SERVER_MSG: Authentication failed! Connection closing.");
                connection.close(); // Đuổi client ra ngoài nếu token sai
            }
            return;
        }

        // 2. CHẶN TRUY CẬP (Nếu chưa xác thực)
        String userId = activeSessions.get(connectionId);
        if (userId == null) {
            LOG.warn("🔴 Unauthenticated message attempt from " + connectionId);
            connection.sendTextAndAwait("SERVER_MSG: Please authenticate first using AUTH: <token>");
            return;
        }

        // 3. XỬ LÝ TIN NHẮN CHAT BÌNH THƯỜNG
        LOG.info("📩 Message from userId [" + userId + "]: " + message);
        // Hiện tại Client đang gọi API POST để nhắn tin nên ta chỉ cần in log ở đây
    }

    @OnClose
    public void onClose(WebSocketConnection connection) {
        String connectionId = connection.id();
        
        // Dọn dẹp session
        String userId = activeSessions.remove(connectionId);
        
        // Xóa session khỏi SessionManager (Ngừng gửi tin nhắn)
        sessionManager.removeSession(connectionId);
        
        // THÊM MỚI: Xóa session khỏi Redis (Chuyển sang trạng thái Offline / cập nhật LastOnline)
        if (userId != null) {
            userSessionService.removeSession(userId, connectionId);
        }
        
        LOG.info("🔴 Client disconnected - userId: " + (userId != null ? userId : "Unauthenticated"));
    }
}