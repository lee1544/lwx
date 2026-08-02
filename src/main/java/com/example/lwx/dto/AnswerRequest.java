package com.example.lwx.dto;

import com.example.lwx.entity.StudyMode;
import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class AnswerRequest {
    @NotNull(message = "单词ID不能为空")
    private Long wordId;
    @NotNull(message = "学习模式不能为空")
    private StudyMode mode;
    @NotNull(message = "答题结果不能为空")
    private Boolean correct;
}
