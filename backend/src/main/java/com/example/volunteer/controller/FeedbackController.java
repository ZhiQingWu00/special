package com.example.volunteer.controller;

import com.example.volunteer.model.Feedback;
import com.example.volunteer.model.User;
import com.example.volunteer.service.FeedbackService;
import com.example.volunteer.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

/**
 * 效果反馈控制器，处理效果反馈相关的API请求
 */
@RestController
@RequestMapping({"/api/app/feedback", "/api/admin/feedback"})
public class FeedbackController {

    private final FeedbackService feedbackService;
    private final UserService userService;

    @Autowired
    public FeedbackController(FeedbackService feedbackService, UserService userService) {
        this.feedbackService = feedbackService;
        this.userService = userService;
    }

    private User getCurrentUser(Authentication authentication) {
        if (authentication == null || authentication.getPrincipal() == null) {
            return null;
        }

        Object principal = authentication.getPrincipal();
        if (!(principal instanceof UserDetails)) {
            return null;
        }

        String identifier = ((UserDetails) principal).getUsername();
        User user = userService.getByOpenid(identifier);
        if (user == null) {
            user = userService.getByUsername(identifier);
        }
        return user;
    }

    /**
     * 创建效果反馈
     * @param authentication 认证信息
     * @param feedback 效果反馈对象
     * @return 创建的效果反馈
     */
    @PostMapping
    public ResponseEntity<Feedback> createFeedback(Authentication authentication, @RequestBody Feedback feedback) {
        try {
            User currentUser = getCurrentUser(authentication);
            if (currentUser == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
            }

            feedback.setUserId(currentUser.getId());
            
            // 创建反馈
            Feedback createdFeedback = feedbackService.createFeedback(feedback);
            return ResponseEntity.status(HttpStatus.CREATED).body(createdFeedback);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * 获取信息的反馈统计
     * @param informationId 信息ID
     * @return 反馈统计结果，包含总反馈数、有用数、无用数
     */
    @GetMapping("/stats/{informationId}")
    public ResponseEntity<Map<String, Object>> getFeedbackStats(@PathVariable Long informationId) {
        try {
            Map<String, Object> stats = feedbackService.getFeedbackStats(informationId);
            return ResponseEntity.ok(stats);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * 检查用户是否已经反馈过
     * @param userId 用户ID
     * @param informationId 信息ID
     * @return 是否已反馈
     */
    @GetMapping("/check")
    public ResponseEntity<Map<String, Boolean>> checkUserFeedback(
            @RequestParam Long userId,
            @RequestParam Long informationId) {
        try {
            boolean hasFeedback = feedbackService.checkUserFeedback(userId, informationId);
            Map<String, Boolean> result = Map.of("hasFeedback", hasFeedback);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}
