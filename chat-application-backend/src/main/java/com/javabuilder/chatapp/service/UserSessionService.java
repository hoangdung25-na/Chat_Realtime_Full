package com.javabuilder.chatapp.service;

import com.javabuilder.chatapp.entity.UserPresence;
import com.javabuilder.chatapp.entity.UserSession;
import io.quarkus.redis.datasource.RedisDataSource;
import io.quarkus.redis.datasource.keys.KeyCommands;
import io.quarkus.redis.datasource.set.SetCommands;
import io.quarkus.redis.datasource.value.SetArgs;
import io.quarkus.redis.datasource.value.ValueCommands;
import jakarta.enterprise.context.ApplicationScoped;

import java.time.Duration;
import java.time.Instant;
import java.util.Optional;

@ApplicationScoped
public class UserSessionService {

    private static final String SESSION_PREFIX  = "ws:session:";
    private static final String USER_SESSIONS   = "ws:user:%s:sessions";
    private static final String PRESENCE_PREFIX = "ws:presence:";

    private static final Duration SESSION_TTL  = Duration.ofHours(24);
    private static final Duration PRESENCE_TTL = Duration.ofDays(30);

    // Cấu hình các bộ thao tác Redis chia theo kiểu dữ liệu
    private final ValueCommands<String, UserSession> sessionCommands;
    private final ValueCommands<String, UserPresence> presenceCommands;
    private final SetCommands<String, String> userSessionSetCommands;
    private final KeyCommands<String> keyCommands;

    public UserSessionService(RedisDataSource ds) {
        this.sessionCommands = ds.value(UserSession.class);
        this.presenceCommands = ds.value(UserPresence.class);
        this.userSessionSetCommands = ds.set(String.class);
        this.keyCommands = ds.key();
    }

    public void saveSession(String userId, String sessionId) {
        UserSession userSession = UserSession.builder()
                .userId(userId)
                .sessionId(sessionId)
                .connectedAt(Instant.now())
                .build();

        // Lưu session (Kèm theo thời gian sống TTL)
        sessionCommands.set(SESSION_PREFIX + sessionId, userSession, new SetArgs().ex(SESSION_TTL));

        String userSessionsKey = String.format(USER_SESSIONS, userId);
        userSessionSetCommands.sadd(userSessionsKey, sessionId);
        keyCommands.expire(userSessionsKey, SESSION_TTL);
    }

    public void removeSession(String userId, String sessionId) {
        keyCommands.del(SESSION_PREFIX + sessionId);

        String userSessionKey = String.format(USER_SESSIONS, userId);
        userSessionSetCommands.srem(userSessionKey, sessionId);

        if (!isOnline(userId)) {
            UserPresence userPresence = UserPresence.builder()
                    .userId(userId)
                    .lastOnlineAt(Instant.now())
                    .build();
            presenceCommands.set(PRESENCE_PREFIX + userId, userPresence, new SetArgs().ex(PRESENCE_TTL));
        }
    }

    public boolean isOnline(String userId) {
        String userSessionsKey = String.format(USER_SESSIONS, userId);
        long size = userSessionSetCommands.scard(userSessionsKey);
        return size > 0;
    }

    public Optional<UserPresence> getPresence(String userId) {
        UserPresence presence = presenceCommands.get(PRESENCE_PREFIX + userId);
        return Optional.ofNullable(presence);
    }
}