package com.example.lwx.dto;

import lombok.Data;

import java.util.List;

/** 数学正确率详情（家长查看：做题总数 + 错题列表） */
@Data
public class MathAccuracyDetailVO {
    private int todayTotal;
    private int todayCorrect;
    private int todayWrong;
    private int todayAccuracy;
    private int totalTotal;
    private int totalCorrect;
    private int totalWrong;
    private int totalAccuracy;
    /** 今日错题（去重，含当日错误次数） */
    private List<WrongItem> todayWrongs;
    /** 错题本未消灭的题 */
    private List<WrongItem> bookWrongs;

    @Data
    public static class WrongItem {
        private String problem;
        private String answer;
        /** 孩子最近一次作答 */
        private String userAnswer;
        private String typeName;
        private int level;
        /** 今日答错次数 */
        private int wrongCount;
        /** 最近一次答错时间 HH:mm */
        private String wrongAt;
    }
}
