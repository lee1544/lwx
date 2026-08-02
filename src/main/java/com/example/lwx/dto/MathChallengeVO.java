package com.example.lwx.dto;

import lombok.Data;

import java.time.LocalDate;
import java.util.List;

/** 口算闯关任务组视图：组号 + 日期 + 完成状态 + 10 道题（含答错标记） */
@Data
public class MathChallengeVO {
    private Long id;
    private Integer taskNo;
    private LocalDate taskDate;
    private Boolean completed;
    private List<Item> problems;

    @Data
    public static class Item {
        private String problem;
        private String answer;
        private String type;
        private Integer level;
        /** 首次作答是否答错（历史成绩单用） */
        private Boolean wrong = false;
    }
}
