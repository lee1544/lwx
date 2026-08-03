package com.example.lwx.service;

import com.example.lwx.entity.UserProfile;
import com.example.lwx.exception.BusinessException;
import com.example.lwx.repository.UserProfileRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.servlet.http.HttpSession;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/** 账号体系：登录/登出 + 后端分配账号（无注册功能） */
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserProfileRepository userProfileRepository;
    private final BCryptPasswordEncoder passwordEncoder;
    private final HttpSession session;

    public UserProfile login(String username, String password) {
        UserProfile profile = userProfileRepository.findByUsername(username)
                .orElseThrow(() -> new BusinessException("用户名或密码错误"));
        if (password == null || !passwordEncoder.matches(password, profile.getPasswordHash())) {
            throw new BusinessException("用户名或密码错误");
        }
        session.setAttribute(CurrentUserService.SESSION_KEY, profile.getId());
        return profile;
    }

    public void logout() {
        session.invalidate();
    }

    /** 后端分配账号：管理员创建新用户（起始数据为零） */
    @Transactional
    public UserProfile createUser(String username, String password, String nickname) {
        if (username == null || username.trim().isEmpty()) {
            throw new BusinessException("用户名不能为空");
        }
        if (password == null || password.length() < 4) {
            throw new BusinessException("密码至少 4 位");
        }
        String uname = username.trim();
        if (userProfileRepository.findByUsername(uname).isPresent()) {
            throw new BusinessException("用户名已存在");
        }
        UserProfile p = new UserProfile();
        p.setId(nextId());
        p.setUsername(uname);
        p.setPasswordHash(passwordEncoder.encode(password));
        p.setNickname(nickname);
        p.setTotalStars(0);
        p.setMathTotalStars(0);
        p.setStreakDays(0);
        return userProfileRepository.save(p);
    }

    private Long nextId() {
        return userProfileRepository.findTopByOrderByIdDesc()
                .map(u -> u.getId() + 1).orElse(1L);
    }

    /** 已分配的所有账号（管理员查看） */
    public List<UserProfile> listUsers() {
        return userProfileRepository.findAll().stream()
                .sorted(Comparator.comparing(UserProfile::getId))
                .collect(Collectors.toList());
    }

    /** 修改账号：改用户名/昵称/重置密码（password 为空表示不改） */
    @Transactional
    public UserProfile updateUser(Long id, String username, String password, String nickname) {
        UserProfile p = userProfileRepository.findById(id)
                .orElseThrow(() -> new BusinessException("账号不存在"));
        if (username != null && !username.trim().isEmpty()) {
            String uname = username.trim();
            userProfileRepository.findByUsername(uname).ifPresent(existing -> {
                if (!existing.getId().equals(id)) {
                    throw new BusinessException("用户名已存在");
                }
            });
            p.setUsername(uname);
        }
        if (password != null && !password.trim().isEmpty()) {
            if (password.trim().length() < 4) {
                throw new BusinessException("密码至少 4 位");
            }
            p.setPasswordHash(passwordEncoder.encode(password.trim()));
        }
        if (nickname != null) {
            p.setNickname(nickname.trim());
        }
        return userProfileRepository.save(p);
    }
}
