package com.example.lwx.dto;

import lombok.Data;

import java.util.List;

@Data
public class DashboardVO {
    private int totalStars;
    private int streakDays;
    /** 今日已学（去重单词数） */
    private long todayWords;
    /** 今日正确率（0-100，无答题为 0） */
    private int todayAccuracy;
    /** 今日学习时长（秒，背单词+数学合计） */
    private int todayStudySeconds;
    /** 今日背单词时长（秒） */
    private int todayWordSeconds;
    /** 今日数学时长（秒） */
    private int todayMathSeconds;
    private List<UnitProgressVO> unitProgress;
}
