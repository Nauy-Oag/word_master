package com.wordmaster.dto;

import lombok.Builder;
import lombok.Data;

/**
 * 学习统计响应 DTO
 */
@Data
@Builder
public class StudyStatsResponse {
    
    private Integer todayLearned;    // 今日已学
    private Integer pendingReview;   // 待复习
    private Integer mastered;        // 已掌握
    private Integer total;           // 总学习数
}

