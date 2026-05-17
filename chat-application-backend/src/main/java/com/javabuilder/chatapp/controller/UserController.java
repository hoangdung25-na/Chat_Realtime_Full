package com.javabuilder.chatapp.controller;

import com.javabuilder.chatapp.dto.request.CreateUserRequest;
import com.javabuilder.chatapp.dto.response.ApiResponse;
import com.javabuilder.chatapp.dto.response.CreateUserResponse;
import com.javabuilder.chatapp.dto.response.PageResponse;
import com.javabuilder.chatapp.dto.response.UserDetailResponse;
import com.javabuilder.chatapp.service.UserService;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import lombok.RequiredArgsConstructor;
import org.eclipse.microprofile.jwt.JsonWebToken;

@Path("/api/v1/users") // Tương đương @RequestMapping
@Produces(MediaType.APPLICATION_JSON) // Khai báo API này luôn trả về JSON
@Consumes(MediaType.APPLICATION_JSON) // Khai báo API này nhận vào JSON
@RequiredArgsConstructor
public class UserController {
    private final JsonWebToken jwt;
    
    private final UserService userService;
    
    @POST // Tương đương @PostMapping
    public ApiResponse<CreateUserResponse> createUser(@Valid CreateUserRequest request) {
        // Không cần @RequestBody, JAX-RS tự động hiểu param là body
        var data = userService.createUser(request);
        
        return ApiResponse.<CreateUserResponse>builder()
                .code(200) // Trả thẳng mã 200 thay vì gọi HttpStatus
                .message("User created successfully")
                .data(data)
                .build();
    }
    @GET
    @Path("/me") // Lấy thông tin cá nhân
    public ApiResponse<UserDetailResponse> myInfo() {
        var userId = jwt.getSubject();
        var data = userService.myInfo(userId);

        return ApiResponse.<UserDetailResponse>builder()
                .code(200)
                .message("User info retrieved successfully")
                .data(data)
                .build();
    }

    @GET
    @Path("/search")
    public ApiResponse<PageResponse<UserDetailResponse>> searchUser(
            @QueryParam("page") @DefaultValue("1") int page,
            @QueryParam("size") @DefaultValue("5") int size,
            @QueryParam("keyword") @DefaultValue("") String keyword) {

        // 1. Lấy Id của user hiện tại từ JWT (Đã có biến jwt khai báo ở đầu class)
        String currentUserId = jwt.getSubject();

        // 2. Truyền sang Service
        var data = userService.searchUsers(currentUserId, keyword, page, size);

        return ApiResponse.<PageResponse<UserDetailResponse>>builder()
                .code(200)
                .message("Users retrieved successfully")
                .data(data)
                .build();
    }
}