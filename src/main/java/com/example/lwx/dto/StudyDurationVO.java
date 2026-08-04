package com.example.lwx.dto;

import lombok.Data;

import java.util.List;

@Data
public class StudyDurationVO {
    /** 今日累计学习时长（秒） */
    private int todaySeconds;
    /** 今日背单词时长（秒） */
    private int todayWordSeconds;
    /** 今日数学时长（秒） */
    private int todayMathSeconds;
    /** 最近 7 天（含今天），按日期升序，含 word/math 分类明细 */
    private List<DayStat> weekDays;

    @Data
    public static class DayStat {
        private String date;
        private int seconds;
        private int wordSeconds;
        private int mathSeconds;
    }
}
