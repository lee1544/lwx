package com.example.lwx.entity;

import lombok.Data;

import javax.persistence.*;
import java.time.LocalDate;

/** 学习时长按天累计（一个用户一天一分类一行，活跃时长累加） */
@Data
@Entity
@Table(name = "study_duration", uniqueConstraints = {
        @UniqueConstraint(name = "uk_study_user_date_cat", columnNames = {"user_id", "study_date", "category"})
})
public class StudyDuration {
    /** 分类：word=背单词，math=数学 */
    public static final String CATEGORY_WORD = "word";
    public static final String CATEGORY_MATH = "math";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "user_id", nullable = false)
    private Long userId;
    @Column(name = "study_date", nullable = false)
    private LocalDate studyDate;
    @Column(name = "category", nullable = false, length = 16)
    private String category = CATEGORY_WORD;
    @Column(name = "duration_seconds", nullable = false)
    private Integer durationSeconds = 0;
}
