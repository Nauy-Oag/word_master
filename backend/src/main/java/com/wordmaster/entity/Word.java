package com.wordmaster.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 单词实体类
 */
@Data
@TableName("words")
public class Word {
    
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private String word;
    
    private String phonetic;
    
    private String definition;
    
    private String exampleSentence;
    
    private Integer difficultyLevel;
    
    private String category;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
    
    @TableLogic
    private Integer deleted;
}

