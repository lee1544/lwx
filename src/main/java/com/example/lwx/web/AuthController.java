package com.example.lwx.web;

import com.example.lwx.dto.CreateUserRequest;
import com.example.lwx.dto.LoginRequest;
import com.example.lwx.dto.UserVO;
import com.example.lwx.entity.UserProfile;
import com.example.lwx.exception.ApiResponse;
import com.example.lwx.service.AuthService;
import com.example.lwx.service.CurrentUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final CurrentUserService currentUserService;

    @PostMapping("/login")
    public ApiResponse<UserVO> login(@RequestBody LoginRequest req) {
        return ApiResponse.success(UserVO.from(authService.login(req.getUsername(), req.getPassword())));
    }

    @PostMapping("/logout")
    public ApiResponse<Void> logout() {
        authService.logout();
        return ApiResponse.success(null);
    }

    @GetMapping("/me")
    public ApiResponse<UserVO> me() {
        return ApiResponse.success(UserVO.from(currentUserService.currentUser()));
    }

    /** 已分配的账号列表（需管理员） */
    @GetMapping("/users")
    public ApiResponse<List<UserVO>> listUsers() {
        currentUserService.requireAdmin();
        return ApiResponse.success(authService.listUsers().stream()
                .map(UserVO::from).collect(Collectors.toList()));
    }

    /** 后端分配账号（无注册，需管理员）：管理员创建用户 */
    @PostMapping("/users")
    public ApiResponse<UserVO> createUser(@RequestBody CreateUserRequest req) {
        currentUserService.requireAdmin();
        return ApiResponse.success(UserVO.from(
                authService.createUser(req.getUsername(), req.getPassword(), req.getNickname())));
    }

    /** 修改账号（需管理员）：改用户名/昵称/重置密码 */
    @PutMapping("/users/{id}")
    public ApiResponse<UserVO> updateUser(@PathVariable Long id, @RequestBody CreateUserRequest req) {
        currentUserService.requireAdmin();
        return ApiResponse.success(UserVO.from(
                authService.updateUser(id, req.getUsername(), req.getPassword(), req.getNickname())));
    }
}
