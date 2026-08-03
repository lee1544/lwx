package com.example.lwx.dto;

import com.example.lwx.entity.UserProfile;
import lombok.Data;

@Data
public class UserVO {
    private Long id;
    private String username;
    private String nickname;
    private String role;

    public static UserVO from(UserProfile p) {
        UserVO vo = new UserVO();
        vo.setId(p.getId());
        vo.setUsername(p.getUsername());
        vo.setNickname(p.getNickname());
        vo.setRole(p.getRole());
        return vo;
    }
}
