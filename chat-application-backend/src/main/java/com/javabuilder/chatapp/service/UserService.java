package com.javabuilder.chatapp.service;

import com.javabuilder.chatapp.dto.request.CreateUserRequest;
import com.javabuilder.chatapp.dto.response.CreateUserResponse;
import com.javabuilder.chatapp.dto.response.PageResponse;
import com.javabuilder.chatapp.dto.response.UserDetailResponse;
import com.javabuilder.chatapp.entity.Role;
import com.javabuilder.chatapp.entity.User;
import com.javabuilder.chatapp.exception.AppException;
import com.javabuilder.chatapp.exception.ErrorCode;
import com.javabuilder.chatapp.repository.RoleRepository;
import com.javabuilder.chatapp.repository.UserRepository;
import io.quarkus.elytron.security.common.BcryptUtil;
import io.quarkus.panache.common.Page;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

import static com.javabuilder.chatapp.constant.AppConstant.USER_ROLE;

@ApplicationScoped // Thay thế @Service
@RequiredArgsConstructor
@Slf4j
public class UserService {
    
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    
    @Transactional(rollbackOn = Exception.class) // Đổi từ rollbackFor sang rollbackOn
    public CreateUserResponse createUser(CreateUserRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new AppException(ErrorCode.USER_EXISTED);
        }
        
        User user = User.builder()
                .email(request.getEmail())
                .username(request.getUsername())
                // Dùng thư viện mã hóa mặc định cực nhanh của Quarkus
                .password(BcryptUtil.bcryptHash(request.getPassword())) 
                .build();
        
        Role role = roleRepository.findByName(USER_ROLE)
                .orElseGet(() -> {
                    Role newRole = Role.builder().name(USER_ROLE).build();
                    roleRepository.persist(newRole); // Panache dùng persist thay vì save
                    return newRole;
                });
                
        user.addRole(role);
        
        userRepository.persist(user); // Panache dùng persist
        
        return CreateUserResponse.builder()
                .username(user.getUsername())
                .email(user.getEmail())
                .build();
    }
    public UserDetailResponse myInfo(String userId) {
        return userRepository.findByIdOptional(userId)
                .map(user -> UserDetailResponse.builder()
                        .userId(user.getId())
                        .email(user.getEmail())
                        .username(user.getUsername())
                        .build())
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));
    }

    public PageResponse<UserDetailResponse> searchUsers(String currentUserId, String keyword, int page, int size) {

        if (currentUserId == null) throw new AppException(ErrorCode.UNAUTHORIZED);

        // 1. Gọi hàm loại trừ chính mình ngay từ câu SQL dưới DB
        var query = userRepository.searchUsersExcludingSelf(keyword, currentUserId);

        // 2. Phân trang chuẩn (Quarkus Panache tính trang từ số 0)
        query.page(Page.of(page - 1, size));

        // 3. Map thẳng sang DTO mà không cần dùng .filter() ở Java nữa
        List<UserDetailResponse> content = query.list().stream()
                .map(user -> UserDetailResponse.builder()
                        .userId(user.getId())
                        .email(user.getEmail())
                        .username(user.getUsername())
                        .build())
                .toList();

        // 4. Trả về thông tin phân trang chính xác 100%
        return PageResponse.<UserDetailResponse>builder()
                .currentPage(page)
                .pageSize(size)
                .totalPages(query.pageCount())
                .totalElements(query.count())
                .content(content)
                .build();
    }
}