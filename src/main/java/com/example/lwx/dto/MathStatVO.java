package com.example.lwx.dto;

import lombok.Data;

/** 数学首页统计 */
@Data
public class MathStatVO {
    private int totalStars;
    private int streakDays;
    /** 今日已做题数 */
    private long todayCount;
    /** 今日正确率（0-100） */
    private int todayAccuracy;
    /** 累计正确率（0-100） */
    private int totalAccuracy;
    /** 错题本待消灭数 */
    private int wrongCount;
}
