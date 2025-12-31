package com.wordmaster.controller;

import com.wordmaster.common.Result;
import com.wordmaster.dto.StudyFeedbackRequest;
import com.wordmaster.dto.StudyStatsResponse;
import com.wordmaster.service.StudyService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 学习控制器
 */
@Tag(name = "学习管理", description = "学习反馈、统计相关接口")
@RestController
@RequestMapping("/study")
@RequiredArgsConstructor
public class StudyController {
    
    private final StudyService studyService;
    
    @Operation(summary = "提交学习反馈")
    @PostMapping("/feedback")
    public Result<Void> submitFeedback(
            @Valid @RequestBody StudyFeedbackRequest request,
            HttpServletRequest httpRequest) {
        Long userId = (Long) httpRequest.getAttribute("userId");
        studyService.processFeedback(userId, request);
        return Result.success("反馈提交成功", null);
    }
    
    @Operation(summary = "获取学习统计")
    @GetMapping("/stats")
    public Result<StudyStatsResponse> getStudyStats(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        StudyStatsResponse stats = studyService.getStudyStats(userId);
        return Result.success(stats);
    }
}

