package com.wordmaster.service;

import com.wordmaster.dto.StudyFeedbackRequest;
import com.wordmaster.dto.StudyStatsResponse;

/**
 * 学习服务接口
 */
public interface StudyService {
    
    /**
     * 处理学习反馈
     */
    void processFeedback(Long userId, StudyFeedbackRequest request);
    
    /**
     * 获取学习统计
     */
    StudyStatsResponse getStudyStats(Long userId);
}

