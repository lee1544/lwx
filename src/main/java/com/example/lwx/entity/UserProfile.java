package com.example.lwx.entity;

import lombok.Data;

import javax.persistence.*;
import java.time.LocalDate;

@Data
@Entity
@Table(name = "user_profile")
public class UserProfile {
    @Id
    private Long id;
    @Column(length = 32)
    private String nickname;
    private Integer totalStars = 0;
    private Integer mathTotalStars = 0;
    private Integer streakDays = 0;
    private LocalDate lastCheckinDate;
}
