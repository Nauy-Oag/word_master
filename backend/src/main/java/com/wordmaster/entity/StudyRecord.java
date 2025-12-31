package com.wordmaster.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 学习记录实体类
 */
@Data
@TableName("study_records")
public class StudyRecord {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long userId;
    
    private Long wordId;
    
    /**
     * 掌握程度 0-5
     * 0: 未学习
     * 1: 刚学
     * 2: 模糊
     * 3: 记住
     * 4: 熟悉
     * 5: 精通
     */
    private Integer masteryLevel;
    
    private Integer reviewCount;
    
    private Integer correctCount;
    
    private LocalDateTime nextReviewTime;
    
    private LocalDateTime lastReviewedAt;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}

