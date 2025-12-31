package com.wordmaster.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.wordmaster.entity.StudyRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 学习记录 Mapper
 */
@Mapper
public interface StudyRecordMapper extends BaseMapper<StudyRecord> {
    
    /**
     * 统计用户今日已学单词数
     */
    @Select("SELECT COUNT(*) FROM study_records WHERE user_id = #{userId} AND DATE(last_reviewed_at) = CURDATE()")
    Integer countTodayLearned(@Param("userId") Long userId);
    
    /**
     * 统计用户待复习单词数
     */
    @Select("SELECT COUNT(*) FROM study_records WHERE user_id = #{userId} AND next_review_time <= NOW()")
    Integer countPendingReview(@Param("userId") Long userId);
    
    /**
     * 统计用户已掌握单词数 (mastery_level >= 4)
     */
    @Select("SELECT COUNT(*) FROM study_records WHERE user_id = #{userId} AND mastery_level >= 4")
    Integer countMastered(@Param("userId") Long userId);
    
    /**
     * 统计用户总学习单词数
     */
    @Select("SELECT COUNT(*) FROM study_records WHERE user_id = #{userId}")
    Integer countTotal(@Param("userId") Long userId);
}

