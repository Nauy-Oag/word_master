package com.wordmaster.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.wordmaster.dto.WordVO;
import com.wordmaster.entity.Word;

import java.util.List;

/**
 * 单词服务接口
 */
public interface WordService {
    
    /**
     * 分页查询单词列表
     */
    IPage<Word> getWordList(Integer page, Integer size, String keyword, String category, Integer difficulty);
    
    /**
     * 获取单词详情
     */
    WordVO getWordDetail(Long wordId, Long userId);
    
    /**
     * 获取待学习的单词列表（新词 + 待复习）
     */
    List<WordVO> getStudyWords(Long userId, Integer count);
    
    /**
     * 获取待复习的单词列表
     */
    List<WordVO> getReviewWords(Long userId, Integer count);
    
    /**
     * 获取所有分类
     */
    List<String> getCategories();
}

