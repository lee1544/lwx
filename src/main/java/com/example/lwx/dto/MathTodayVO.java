package com.example.lwx.dto;

import lombok.Data;

import java.util.List;

/** 数学今日做题记录（家长查看） */
@Data
public class MathTodayVO {
    /** 今日做题数 */
    private int todayTotal;
    /** 今日每道题记录，按时间倒序 */
    private List<ProblemItem> problems;

    @Data
    public static class ProblemItem {
        private String problem;
        private String answer;
        /** 孩子的作答 */
        private String userAnswer;
        private String typeName;
        private int level;
        private boolean correct;
        /** 作答时间 HH:mm */
        private String time;
    }
}
