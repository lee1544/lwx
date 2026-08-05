package com.example.lwx.service;

import com.example.lwx.entity.UserProfile;
import com.example.lwx.exception.BusinessException;
import com.example.lwx.repository.UserProfileRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpSession;

/** 从会话中解析当前登录用户，替代原先写死的 DEFAULT_USER_ID */
@Service
@RequiredArgsConstructor
public class CurrentUserService {

    public static final String SESSION_KEY = "userId";

    private final UserProfileRepository userProfileRepository;
    private final HttpSession session;

    public Long currentUserId() {
        Object id = session.getAttribute(SESSION_KEY);
        if (id == null) {
            throw new BusinessException("请先登录");
        }
        return ((Number) id).longValue();
    }

    public UserProfile currentUser() {
        return userProfileRepository.findById(currentUserId())
                .orElseThrow(() -> new BusinessException("登录用户不存在"));
    }

    /** 家长管理功能仅系统管理员可用 */
    public void requireAdmin() {
        UserProfile p = currentUser();
        if (!"ADMIN".equals(p.getRole())) {
            throw new BusinessException("无权限，仅系统管理员可管理账号");
        }
    }

    /**
     * 管理员查看指定学生数据：请求带 userId 时校验管理员并返回目标 id；
     * 不带时返回当前登录用户 id（普通用户读自己的数据）。
     */
    public Long resolveTargetId(Long targetId) {
        if (targetId == null) {
            return currentUserId();
        }
        requireAdmin();
        return targetId;
    }
}
