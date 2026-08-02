package com.example.lwx.dto;

import lombok.Data;

/** 数学错题本条目 */
@Data
public class MathWrongVO {
    private String problem;
    private String answer;
    private int wrongCount;
    /** 还差几次连对才能消灭（未消灭时有效） */
    private int remainToResolve;
    /** 是否已消灭 */
    private boolean resolved;
    /** 消灭时间（已消灭时有效，格式 yyyy-MM-dd） */
    private String resolvedAt;
}
