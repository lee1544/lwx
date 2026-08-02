package com.example.lwx.dto;

import com.example.lwx.entity.MathProblemType;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
public class MathAnswerRequest {
    @NotBlank(message = "题面不能为空")
    private String problem;
    @NotBlank(message = "正确答案不能为空")
    private String answer;
    @NotNull(message = "题型不能为空")
    private MathProblemType type;
    /** 难度 1-3 */
    private Integer level;
    /** 孩子的作答（可为空，视为未作答/答错） */
    private String userAnswer;
}
