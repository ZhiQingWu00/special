package com.example.volunteer.controller;

import com.example.volunteer.model.Profile;
import com.example.volunteer.model.User;
import com.example.volunteer.service.ProfileService;
import com.example.volunteer.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 小程序首页档案统计接口
 */
@RestController
@RequestMapping("/api/app/archives")
public class AppArchivesController {

    private final ProfileService profileService;
    private final UserService userService;

    @Autowired
    public AppArchivesController(ProfileService profileService, UserService userService) {
        this.profileService = profileService;
        this.userService = userService;
    }

    private User getCurrentUser(Authentication authentication) {
        if (authentication == null || authentication.getPrincipal() == null) {
            return null;
        }
        Object principal = authentication.getPrincipal();
        String identifier = principal instanceof UserDetails
                ? ((UserDetails) principal).getUsername()
                : String.valueOf(principal);
        User user = userService.getByOpenid(identifier);
        if (user == null) {
            user = userService.getByUsername(identifier);
        }
        return user;
    }

    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getArchivesStats(Authentication authentication) {
        Map<String, Object> response = new HashMap<>();
        User user = getCurrentUser(authentication);
        if (user == null) {
            response.put("success", false);
            response.put("message", "用户未认证");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
        }

        List<Profile> profiles = profileService.getByUserId(user.getId());
        LocalDate today = LocalDate.now();
        long todayAdded = profiles.stream()
                .filter(p -> p.getCreateTime() != null && p.getCreateTime().toLocalDate().isEqual(today))
                .count();

        long pendingReview = profiles.stream()
                .filter(p -> p.getServiceStatus() != null && p.getServiceStatus().contains("待"))
                .count();

        Map<String, Object> data = new HashMap<>();
        data.put("totalArchives", profiles.size());
        data.put("todayAdded", todayAdded);
        data.put("pendingReview", pendingReview);

        response.put("success", true);
        response.put("data", data);
        return ResponseEntity.ok(response);
    }
}
