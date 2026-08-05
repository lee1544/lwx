package com.example.lwx.dto;

import lombok.Data;

/** 管理员查看某学生的汇总数据（英语 + 数学 + 学习时长 + 账号总览） */
@Data
public class AdminStudentVO {
    private Long id;
    private String username;
    private String nickname;
    private int totalStars;
    private int mathTotalStars;
    private int streakDays;

    private DashboardVO dashboard;
    private StudyDurationVO duration;
    private AccuracyDetailVO accuracy;
    private CheckinHistoryVO checkin;
    private TodayWordsVO todayWords;

    private MathStatVO mathStat;
    private MathReportVO mathReport;
    private MathAccuracyDetailVO mathAccuracy;
    private CheckinHistoryVO mathCheckin;
}
