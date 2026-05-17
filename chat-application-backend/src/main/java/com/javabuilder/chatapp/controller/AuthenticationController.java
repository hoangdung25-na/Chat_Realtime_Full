package com.javabuilder.chatapp.controller;

import com.javabuilder.chatapp.dto.request.LoginRequest;
import com.javabuilder.chatapp.dto.response.ApiResponse;
import com.javabuilder.chatapp.dto.response.LoginResponse;
import com.javabuilder.chatapp.service.AuthenticationService;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import lombok.RequiredArgsConstructor;

@Path("/api/v1/auth")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@RequiredArgsConstructor
public class AuthenticationController {
    
    private final AuthenticationService authenticationService;
    
    @POST
    @Path("/login")
    public ApiResponse<LoginResponse> login(@Valid LoginRequest request) {
        var data = authenticationService.login(request);
        
        return ApiResponse.<LoginResponse>builder()
                .code(200)
                .message("Login successfully")
                .data(data)
                .build();
    }
}