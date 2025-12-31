package com.wordmaster.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.wordmaster.common.exception.BusinessException;
import com.wordmaster.dto.StudyFeedbackRequest;
import com.wordmaster.dto.StudyStatsResponse;
import com.wordmaster.entity.StudyRecord;
import com.wordmaster.entity.Word;
import com.wordmaster.mapper.StudyRecordMapper;
import com.wordmaster.mapper.WordMapper;
import com.wordmaster.service.StudyService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * 学习服务实现类
 * 
 * 基于艾宾浩斯遗忘曲线的复习间隔算法:
 * - 不认识: 立即复习 (1分钟后)
 * - 模糊: 缩短间隔 (当前间隔的0.5倍, 最少10分钟)
 * - 认识: 根据掌握程度递增间隔
 *   - 等级1: 5分钟
 *   - 等级2: 30分钟
 *   - 等级3: 12小时
 *   - 等级4: 1天
 *   - 等级5: 3天
 *   - 等级5+: 7天
 */
@Service
@RequiredArgsConstructor
public class StudyServiceImpl implements StudyService {
    
    private final StudyRecordMapper studyRecordMapper;
    private final WordMapper wordMapper;
    
    // 复习间隔常量 (分钟)
    private static final int[] REVIEW_INTERVALS = {1, 5, 30, 720, 1440, 4320, 10080};
    
    @Override
    @Transactional
    public void processFeedback(Long userId, StudyFeedbackRequest request) {
        Long wordId = request.getWordId();
        Integer feedback = request.getFeedback();
        
        // 验证单词是否存在
        Word word = wordMapper.selectById(wordId);
        if (word == null) {
            throw new BusinessException("单词不存在");
        }
        
        // 查询或创建学习记录
        StudyRecord record = studyRecordMapper.selectOne(
                new LambdaQueryWrapper<StudyRecord>()
                        .eq(StudyRecord::getUserId, userId)
                        .eq(StudyRecord::getWordId, wordId)
        );
        
        boolean isNew = (record == null);
        if (isNew) {
            record = new StudyRecord();
            record.setUserId(userId);
            record.setWordId(wordId);
            record.setMasteryLevel(0);
            record.setReviewCount(0);
            record.setCorrectCount(0);
        }
        
        // 更新记录
        LocalDateTime now = LocalDateTime.now();
        record.setLastReviewedAt(now);
        record.setReviewCount(record.getReviewCount() + 1);
        
        int currentLevel = record.getMasteryLevel();
        int newLevel;
        int intervalMinutes;
        
        switch (feedback) {
            case 0: // 不认识 - 立即复习
                newLevel = Math.max(0, currentLevel - 2);
                intervalMinutes = REVIEW_INTERVALS[0]; // 1分钟
                break;
                
            case 1: // 模糊 - 缩短间隔
                newLevel = Math.max(0, currentLevel - 1);
                intervalMinutes = Math.max(10, REVIEW_INTERVALS[Math.min(newLevel, REVIEW_INTERVALS.length - 1)] / 2);
                break;
                
            case 2: // 认识 - 推迟复习
                newLevel = Math.min(5, currentLevel + 1);
                intervalMinutes = REVIEW_INTERVALS[Math.min(newLevel, REVIEW_INTERVALS.length - 1)];
                record.setCorrectCount(record.getCorrectCount() + 1);
                break;
                
            default:
                throw new BusinessException("无效的反馈类型");
        }
        
        record.setMasteryLevel(newLevel);
        record.setNextReviewTime(now.plusMinutes(intervalMinutes));
        
        if (isNew) {
            studyRecordMapper.insert(record);
        } else {
            studyRecordMapper.updateById(record);
        }
    }
    
    @Override
    public StudyStatsResponse getStudyStats(Long userId) {
        Integer todayLearned = studyRecordMapper.countTodayLearned(userId);
        Integer pendingReview = studyRecordMapper.countPendingReview(userId);
        Integer mastered = studyRecordMapper.countMastered(userId);
        Integer total = studyRecordMapper.countTotal(userId);
        
        return StudyStatsResponse.builder()
                .todayLearned(todayLearned != null ? todayLearned : 0)
                .pendingReview(pendingReview != null ? pendingReview : 0)
                .mastered(mastered != null ? mastered : 0)
                .total(total != null ? total : 0)
                .build();
    }
}

