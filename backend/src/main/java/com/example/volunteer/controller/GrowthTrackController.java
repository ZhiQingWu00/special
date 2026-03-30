package com.example.volunteer.controller;

import com.example.volunteer.model.User;
import com.example.volunteer.service.GrowthTrackService;
import com.example.volunteer.service.UserService;
import com.example.volunteer.vo.GrowthTrackVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 成长轨迹控制器
 */
@RestController
@RequestMapping({"/api/app/growth-track", "/api/admin/growth-track"})
public class GrowthTrackController {

    @Autowired
    private GrowthTrackService growthTrackService;
    
    @Autowired
    private UserService userService;

    private User getCurrentUser(Authentication authentication) {
        if (authentication == null || authentication.getPrincipal() == null) {
            return null;
        }

        Object principal = authentication.getPrincipal();
        if ("anonymousUser".equals(principal)) {
            return null;
        }

        String username = principal instanceof UserDetails
                ? ((UserDetails) principal).getUsername()
                : principal.toString();

        User user = userService.getByUsername(username);
        if (user == null) {
            user = userService.getByOpenid(username);
        }
        return user;
    }

    /**
     * 获取用户成长轨迹
     * @return 成长轨迹数据
     */
    @GetMapping("/user")
    public ResponseEntity<?> getUserGrowthTrack() {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            User user = getCurrentUser(authentication);
            
            if (user == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("用户未认证或不存在");
            }
            
            GrowthTrackVO growthTrack = growthTrackService.getGrowthTrack(user.getId());
            return ResponseEntity.ok(growthTrack);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("获取成长轨迹失败: " + e.getMessage());
        }
    }

    /**
     * 获取用户按天统计的学习数据
     * @return 按天统计的数据
     */
    @GetMapping("/daily-stats")
    public ResponseEntity<?> getDailyStats() {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            User user = getCurrentUser(authentication);
            
            if (user == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("用户未认证或不存在");
            }

            Map<String, Map<String, Object>> dailyStats = growthTrackService.getDailyStats(user.getId());
            return ResponseEntity.ok(dailyStats);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("获取按天统计数据失败: " + e.getMessage());
        }
    }

    /**
     * 获取用户学习进度统计
     * @return 学习进度统计
     */
    @GetMapping("/progress-stats")
    public ResponseEntity<?> getProgressStats() {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            User user = getCurrentUser(authentication);
            
            if (user == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("用户未认证或不存在");
            }

            Map<String, Object> progressStats = growthTrackService.getProgressStats(user.getId());
            return ResponseEntity.ok(progressStats);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("获取学习进度统计失败: " + e.getMessage());
        }
    }
}
