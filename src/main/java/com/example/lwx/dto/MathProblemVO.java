package com.example.lwx.dto;

import lombok.Data;

/** 一道数学题（下发给前端，含答案由前端本地判卷提交，answer 仅在需要时使用） */
@Data
public class MathProblemVO {
    /** 题面，如 0.25 × 4 */
    private String problem;
    /** 正确答案（规范化字符串） */
    private String answer;
    /** 题型 DECIMAL/INTEGER/SMART */
    private String type;
    /** 难度 1-3 */
    private int level;
}
