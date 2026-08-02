package com.example.lwx.dto;

import lombok.Data;

import java.util.List;

/** 英语正确率详情（家长查看：做题总数 + 错题列表） */
@Data
public class AccuracyDetailVO {
    private int todayTotal;
    private int todayCorrect;
    private int todayWrong;
    private int todayAccuracy;
    private int totalTotal;
    private int totalCorrect;
    private int totalWrong;
    private int totalAccuracy;
    /** 今日错词（去重，含当日错误次数） */
    private List<WrongItem> todayWrongs;
    /** 错词本未消灭的词 */
    private List<WrongItem> bookWrongs;

    @Data
    public static class WrongItem {
        private Long wordId;
        private String english;
        private String chinese;
        private String phonetic;
        /** 该词当日涉及的题型，如 选择题/拼写 */
        private String modeNames;
        /** 今日答错次数 */
        private int wrongCount;
        /** 最近一次答错时间 HH:mm */
        private String wrongAt;
    }
}
