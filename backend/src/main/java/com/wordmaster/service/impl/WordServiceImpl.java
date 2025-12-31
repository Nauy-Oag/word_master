package com.wordmaster.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wordmaster.dto.WordVO;
import com.wordmaster.entity.StudyRecord;
import com.wordmaster.entity.Word;
import com.wordmaster.mapper.StudyRecordMapper;
import com.wordmaster.mapper.WordMapper;
import com.wordmaster.service.WordService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 单词服务实现类
 */
@Service
@RequiredArgsConstructor
public class WordServiceImpl implements WordService {
    
    private final WordMapper wordMapper;
    private final StudyRecordMapper studyRecordMapper;
    
    @Override
    public IPage<Word> getWordList(Integer page, Integer size, String keyword, String category, Integer difficulty) {
        LambdaQueryWrapper<Word> wrapper = new LambdaQueryWrapper<>();
        
        if (StringUtils.hasText(keyword)) {
            wrapper.like(Word::getWord, keyword)
                    .or()
                    .like(Word::getDefinition, keyword);
        }
        
        if (StringUtils.hasText(category)) {
            wrapper.eq(Word::getCategory, category);
        }
        
        if (difficulty != null) {
            wrapper.eq(Word::getDifficultyLevel, difficulty);
        }
        
        wrapper.orderByAsc(Word::getWord);
        
        return wordMapper.selectPage(new Page<>(page, size), wrapper);
    }
    
    @Override
    public WordVO getWordDetail(Long wordId, Long userId) {
        Word word = wordMapper.selectById(wordId);
        if (word == null) {
            return null;
        }
        
        WordVO vo = convertToVO(word);
        
        // 查询学习记录
        StudyRecord record = studyRecordMapper.selectOne(
                new LambdaQueryWrapper<StudyRecord>()
                        .eq(StudyRecord::getUserId, userId)
                        .eq(StudyRecord::getWordId, wordId)
        );
        
        if (record != null) {
            vo.setMasteryLevel(record.getMasteryLevel());
            vo.setNextReviewTime(record.getNextReviewTime());
            vo.setLastReviewedAt(record.getLastReviewedAt());
            vo.setIsNew(false);
        } else {
            vo.setIsNew(true);
        }
        
        return vo;
    }
    
    @Override
    public List<WordVO> getStudyWords(Long userId, Integer count) {
        List<WordVO> result = new ArrayList<>();
        
        // 1. 获取待复习单词
        List<WordVO> reviewWords = getReviewWords(userId, count);
        result.addAll(reviewWords);
        
        // 2. 如果不够，补充新词
        int remaining = count - result.size();
        if (remaining > 0) {
            // 获取用户已学过的单词ID
            List<StudyRecord> records = studyRecordMapper.selectList(
                    new LambdaQueryWrapper<StudyRecord>()
                            .eq(StudyRecord::getUserId, userId)
                            .select(StudyRecord::getWordId)
            );
            List<Long> learnedWordIds = records.stream()
                    .map(StudyRecord::getWordId)
                    .collect(Collectors.toList());
            
            // 获取新词
            LambdaQueryWrapper<Word> wrapper = new LambdaQueryWrapper<>();
            if (!learnedWordIds.isEmpty()) {
                wrapper.notIn(Word::getId, learnedWordIds);
            }
            wrapper.orderByAsc(Word::getDifficultyLevel);
            wrapper.last("LIMIT " + remaining);
            
            List<Word> newWords = wordMapper.selectList(wrapper);
            for (Word word : newWords) {
                WordVO vo = convertToVO(word);
                vo.setIsNew(true);
                result.add(vo);
            }
        }
        
        return result;
    }
    
    @Override
    public List<WordVO> getReviewWords(Long userId, Integer count) {
        // 获取待复习记录
        List<StudyRecord> records = studyRecordMapper.selectList(
                new LambdaQueryWrapper<StudyRecord>()
                        .eq(StudyRecord::getUserId, userId)
                        .le(StudyRecord::getNextReviewTime, LocalDateTime.now())
                        .orderByAsc(StudyRecord::getNextReviewTime)
                        .last("LIMIT " + count)
        );
        
        if (records.isEmpty()) {
            return new ArrayList<>();
        }
        
        // 获取单词详情
        List<Long> wordIds = records.stream()
                .map(StudyRecord::getWordId)
                .collect(Collectors.toList());
        
        List<Word> words = wordMapper.selectBatchIds(wordIds);
        Map<Long, Word> wordMap = words.stream()
                .collect(Collectors.toMap(Word::getId, w -> w));
        
        Map<Long, StudyRecord> recordMap = records.stream()
                .collect(Collectors.toMap(StudyRecord::getWordId, r -> r));
        
        List<WordVO> result = new ArrayList<>();
        for (Long wordId : wordIds) {
            Word word = wordMap.get(wordId);
            if (word != null) {
                WordVO vo = convertToVO(word);
                StudyRecord record = recordMap.get(wordId);
                vo.setMasteryLevel(record.getMasteryLevel());
                vo.setNextReviewTime(record.getNextReviewTime());
                vo.setLastReviewedAt(record.getLastReviewedAt());
                vo.setIsNew(false);
                result.add(vo);
            }
        }
        
        return result;
    }
    
    @Override
    public List<String> getCategories() {
        List<Word> words = wordMapper.selectList(
                new LambdaQueryWrapper<Word>()
                        .select(Word::getCategory)
                        .groupBy(Word::getCategory)
        );
        return words.stream()
                .map(Word::getCategory)
                .distinct()
                .collect(Collectors.toList());
    }
    
    private WordVO convertToVO(Word word) {
        WordVO vo = new WordVO();
        vo.setId(word.getId());
        vo.setWord(word.getWord());
        vo.setPhonetic(word.getPhonetic());
        vo.setDefinition(word.getDefinition());
        vo.setExampleSentence(word.getExampleSentence());
        vo.setDifficultyLevel(word.getDifficultyLevel());
        vo.setCategory(word.getCategory());
        return vo;
    }
}

