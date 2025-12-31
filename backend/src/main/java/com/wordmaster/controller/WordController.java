package com.wordmaster.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.wordmaster.common.Result;
import com.wordmaster.dto.WordVO;
import com.wordmaster.entity.Word;
import com.wordmaster.service.WordService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 单词控制器
 */
@Tag(name = "单词管理", description = "单词查询、学习相关接口")
@RestController
@RequestMapping("/words")
@RequiredArgsConstructor
public class WordController {
    
    private final WordService wordService;
    
    @Operation(summary = "分页查询单词列表")
    @GetMapping
    public Result<IPage<Word>> getWordList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) Integer difficulty) {
        IPage<Word> result = wordService.getWordList(page, size, keyword, category, difficulty);
        return Result.success(result);
    }
    
    @Operation(summary = "获取单词详情")
    @GetMapping("/{id}")
    public Result<WordVO> getWordDetail(@PathVariable Long id, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        WordVO word = wordService.getWordDetail(id, userId);
        return Result.success(word);
    }
    
    @Operation(summary = "获取待学习单词列表")
    @GetMapping("/study")
    public Result<List<WordVO>> getStudyWords(
            @RequestParam(defaultValue = "10") Integer count,
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        List<WordVO> words = wordService.getStudyWords(userId, count);
        return Result.success(words);
    }
    
    @Operation(summary = "获取待复习单词列表")
    @GetMapping("/review")
    public Result<List<WordVO>> getReviewWords(
            @RequestParam(defaultValue = "10") Integer count,
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        List<WordVO> words = wordService.getReviewWords(userId, count);
        return Result.success(words);
    }
    
    @Operation(summary = "获取所有分类")
    @GetMapping("/categories")
    public Result<List<String>> getCategories() {
        List<String> categories = wordService.getCategories();
        return Result.success(categories);
    }
}

