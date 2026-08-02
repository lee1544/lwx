package com.example.lwx.dto;

import lombok.Data;

import java.time.LocalDate;
import java.util.List;

/** 任务组视图：组号 + 日期 + 完成状态 + 10 个词（含答错标记） */
@Data
public class DailyTaskVO {
    private Long id;
    private Integer taskNo;
    private LocalDate taskDate;
    private Boolean completed;
    private List<DailyWordVO> words;

    @Data
    public static class DailyWordVO {
        private Long wordId;
        private String english;
        private String chinese;
        private String phonetic;
        /** 小测中是否答错过（历史成绩单用） */
        private Boolean wrong = false;
    }
}
