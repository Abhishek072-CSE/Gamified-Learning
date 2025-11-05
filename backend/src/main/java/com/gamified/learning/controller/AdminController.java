// AdminController.java
package com.gamified.learning.controller;

import com.gamified.learning.dto.ApiResponse;
import com.gamified.learning.model.Lesson;
import com.gamified.learning.model.Quest;
import com.gamified.learning.service.AnalyticsService;
import com.gamified.learning.service.LessonService;
import com.gamified.learning.service.QuestService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {
    private final LessonService lessonService;
    private final QuestService questService;
    private final AnalyticsService analyticsService;

    @PostMapping("/lessons")
    public ResponseEntity<ApiResponse> createLesson(@RequestBody Lesson lesson) {
        try {
            Lesson createdLesson = lessonService.createLesson(lesson);
            return ResponseEntity.ok(ApiResponse.success("Lesson created successfully", createdLesson));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @PostMapping("/quests")
    public ResponseEntity<ApiResponse> createQuest(@RequestBody Quest quest) {
        try {
            Quest createdQuest = questService.createQuest(quest);
            return ResponseEntity.ok(ApiResponse.success("Quest created successfully", createdQuest));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/analytics")
    public ResponseEntity<ApiResponse> getAnalytics() {
        try {
            var analytics = analyticsService.getAnalyticsSummary();
            return ResponseEntity.ok(ApiResponse.success("Analytics fetched successfully", analytics));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }
}