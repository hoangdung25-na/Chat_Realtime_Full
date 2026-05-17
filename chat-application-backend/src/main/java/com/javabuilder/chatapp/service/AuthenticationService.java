package com.javabuilder.chatapp.service;

import com.javabuilder.chatapp.dto.request.LoginRequest;
import com.javabuilder.chatapp.dto.response.LoginResponse;
import com.javabuilder.chatapp.entity.User;
import com.javabuilder.chatapp.exception.AppException;
import com.javabuilder.chatapp.exception.ErrorCode;
import com.javabuilder.chatapp.repository.UserRepository;
import io.quarkus.elytron.security.common.BcryptUtil;
import io.smallrye.jwt.algorithm.SignatureAlgorithm;
import io.smallrye.jwt.build.Jwt;
import jakarta.enterprise.context.ApplicationScoped;
import lombok.RequiredArgsConstructor;
import org.eclipse.microprofile.config.inject.ConfigProperty;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets; // Import cái này
import java.time.Duration;
import java.util.Set;
import java.util.stream.Collectors;

@ApplicationScoped
@RequiredArgsConstructor
public class AuthenticationService {
    
    private final UserRepository userRepository;
    
    @ConfigProperty(name = "jwt.secret-key")
    String secretKeyString;
    
    public LoginResponse login(LoginRequest request) {
        
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));
        
        if (!BcryptUtil.matches(request.getPassword(), user.getPassword())) {
            throw new AppException(ErrorCode.UNAUTHORIZED);
        }
        
        Set<String> roles = user.getUserHasRoles().stream()
                .map(uhr -> uhr.getRole().getName())
                .collect(Collectors.toSet());
        
        // --- ĐÂY LÀ ĐIỂM SỬA QUAN TRỌNG NHẤT ---
        // Không dùng Base64 decoder nữa, dùng trực tiếp chuỗi thô UTF-8
        byte[] keyBytes = java.util.Base64.getDecoder().decode(secretKeyString);
        SecretKey secretKey = new SecretKeySpec(keyBytes, "HMACSHA512");
        
        String accessToken = Jwt.issuer("chat-app")
                .upn(user.getEmail())
                .subject(user.getId())
                .groups(roles) 
                .expiresIn(Duration.ofHours(2))
                .jws()
                .algorithm(SignatureAlgorithm.HS512)
                .sign(secretKey);
        
        String refreshToken = Jwt.issuer("chat-app")
                .upn(user.getEmail())
                .subject(user.getId())
                .expiresIn(Duration.ofDays(14))
                .jws()
                .algorithm(SignatureAlgorithm.HS512)
                .sign(secretKey);
        
        return LoginResponse.builder()
                .userId(user.getId())
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .build();
    }
}