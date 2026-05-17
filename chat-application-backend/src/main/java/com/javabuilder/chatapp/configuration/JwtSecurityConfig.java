package com.javabuilder.chatapp.configuration;

import io.smallrye.jwt.algorithm.SignatureAlgorithm;
import io.smallrye.jwt.auth.principal.JWTAuthContextInfo;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Alternative;
import jakarta.enterprise.inject.Produces;
import jakarta.annotation.Priority;
import org.eclipse.microprofile.config.inject.ConfigProperty;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.util.Base64;

@ApplicationScoped
public class JwtSecurityConfig {

    @ConfigProperty(name = "jwt.secret-key")
    String secretKeyString;

    @Produces
    @Alternative // Đánh dấu đây là bản thay thế
    @Priority(1) // Ép Quarkus ưu tiên dùng bản này (Mức độ 1 là cao nhất)
    public JWTAuthContextInfo produceJwtAuthContextInfo() {
        JWTAuthContextInfo contextInfo = new JWTAuthContextInfo();
        
        contextInfo.setIssuedBy("chat-app");
        contextInfo.setSignatureAlgorithm(SignatureAlgorithm.HS512);
        
        byte[] keyBytes = Base64.getDecoder().decode(secretKeyString);
        SecretKey secretKey = new SecretKeySpec(keyBytes, "HMACSHA512");
        contextInfo.setSecretVerificationKey(secretKey);
        
        return contextInfo;
    }
}