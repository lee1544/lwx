package com.example.lwx.entity;

import lombok.Data;

import javax.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** 口算闯关任务组：每组固定 10 题，全对过关，学完+做完可立即开下一组（对齐英语 DailyTask） */
@Data
@Entity
@Table(name = "math_daily_task")
public class MathDailyTask {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "user_id", nullable = false)
    private Long userId = 1L;
    /** 任务组序号，从 1 递增 */
    @Column(name = "task_no")
    private Integer taskNo;
    @Column(name = "task_date", nullable = false)
    private LocalDate taskDate;
    /**
     * 本组题目序列化串，顺序即出题顺序。
     * 每题 4 段用 \u0001 分隔（题面\u0001答案\u0001题型\u0001难度），题与题之间用 \u0002 分隔。
     */
    @Lob
    @Column(name = "problems", nullable = false)
    private String problems;
    /** 首次作答答错的题目下标，逗号分隔 */
    @Column(name = "wrong_indexes", length = 128)
    private String wrongIndexes;
    private Boolean completed = false;
    private LocalDateTime completedAt;
    private LocalDateTime createdAt;
}
