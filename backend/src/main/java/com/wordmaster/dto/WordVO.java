package com.wordmaster.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 单词视图对象
 */
@Data
public class WordVO {
    
    private Long id;
    private String word;
    private String phonetic;
    private String definition;
    private String exampleSentence;
    private Integer difficultyLevel;
    private String category;
    
    // 学习状态
    private Integer masteryLevel;
    private LocalDateTime nextReviewTime;
    private LocalDateTime lastReviewedAt;
    private Boolean isNew;  // 是否为新词
}

