package com.wordmaster.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 学习反馈请求 DTO
 */
@Data
public class StudyFeedbackRequest {
    
    @NotNull(message = "单词ID不能为空")
    private Long wordId;
    
    /**
     * 反馈类型
     * 0: 不认识 - 立即复习
     * 1: 模糊 - 缩短复习间隔
     * 2: 认识 - 推迟复习
     */
    @NotNull(message = "反馈类型不能为空")
    @Min(value = 0, message = "反馈类型无效")
    @Max(value = 2, message = "反馈类型无效")
    private Integer feedback;
}

