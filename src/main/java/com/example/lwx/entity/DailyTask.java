package com.example.lwx.entity;

import lombok.Data;

import javax.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** 背单词任务：每组固定 10 个词，学完+全对小测后可立即开下一组，不限每天一组 */
@Data
@Entity
@Table(name = "daily_task")
public class DailyTask {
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
    /** 本组 10 个词的 id，逗号分隔，顺序即出题顺序 */
    @Column(name = "word_ids", length = 128, nullable = false)
    private String wordIds;
    /** 小测中答错过的词 id，逗号分隔（首次作答口径） */
    @Column(name = "wrong_word_ids", length = 128)
    private String wrongWordIds;
    private Boolean completed = false;
    private LocalDateTime completedAt;
    private LocalDateTime createdAt;
}
