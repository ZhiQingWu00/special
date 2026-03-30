package com.example.volunteer.controller;

import com.example.volunteer.model.Information;
import com.example.volunteer.model.User;
import com.example.volunteer.service.InformationService;
import com.example.volunteer.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * 小程序信息库只读控制器
 */
@RestController
@RequestMapping("/api/app/library")
public class AppInformationController {

    private final InformationService informationService;
    private final UserService userService;

    private static final Map<Long, Set<Long>> USER_COLLECTIONS = new ConcurrentHashMap<>();

    @Autowired
    public AppInformationController(InformationService informationService, UserService userService) {
        this.informationService = informationService;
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

    @GetMapping("/categories")
    public ResponseEntity<List<String>> getCategories() {
        return ResponseEntity.ok(informationService.getCategories());
    }

    @GetMapping
    public ResponseEntity<List<Information>> getInformationList(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String search) {
        List<Information> informationList;
        if (category != null && !category.isEmpty() && search != null && !search.isEmpty()) {
            informationList = informationService.searchInformation(category, search);
        } else if (category != null && !category.isEmpty()) {
            informationList = informationService.getInformationByCategory(category);
        } else if (search != null && !search.isEmpty()) {
            informationList = informationService.searchInformation(null, search);
        } else {
            informationList = informationService.list();
        }
        return ResponseEntity.ok(informationList);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Information> getInformationById(@PathVariable Long id) {
        Information information = informationService.getInformationById(id);
        if (information == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(information);
    }

    @GetMapping("/recommend")
    public ResponseEntity<List<Information>> getRecommendedInformation(@RequestParam String disabilityType) {
        return ResponseEntity.ok(informationService.recommendInformation(disabilityType));
    }

    /**
     * 根据信息ID推荐相似内容（历史页面兼容）
     */
    @GetMapping("/recommend/{id}")
    public ResponseEntity<Map<String, Object>> getRecommendedInformationById(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();
        Information current = informationService.getInformationById(id);
        if (current == null) {
            response.put("success", false);
            response.put("message", "信息不存在");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }

        List<Information> all = informationService.list();
        List<Information> recommended = all.stream()
                .filter(i -> !id.equals(i.getId()))
                .filter(i -> (current.getCategory() != null && current.getCategory().equals(i.getCategory()))
                        || overlapDisabilityTypes(current.getDisabilityTypes(), i.getDisabilityTypes()))
                .limit(6)
                .collect(Collectors.toList());

        response.put("success", true);
        response.put("data", recommended);
        return ResponseEntity.ok(response);
    }

    /**
     * 获取收藏状态
     */
    @GetMapping("/collection/status/{id}")
    public ResponseEntity<Map<String, Object>> getCollectionStatus(Authentication authentication, @PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();
        User user = getCurrentUser(authentication);
        if (user == null) {
            response.put("success", false);
            response.put("message", "用户未认证");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
        }

        Set<Long> set = USER_COLLECTIONS.getOrDefault(user.getId(), new HashSet<>());
        Map<String, Object> data = new HashMap<>();
        data.put("isCollected", set.contains(id));
        response.put("success", true);
        response.put("data", data);
        return ResponseEntity.ok(response);
    }

    /**
     * 添加收藏
     */
    @PostMapping("/collection/add/{id}")
    public ResponseEntity<Map<String, Object>> addCollection(Authentication authentication, @PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();
        User user = getCurrentUser(authentication);
        if (user == null) {
            response.put("success", false);
            response.put("message", "用户未认证");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
        }
        if (informationService.getInformationById(id) == null) {
            response.put("success", false);
            response.put("message", "信息不存在");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }

        USER_COLLECTIONS.computeIfAbsent(user.getId(), k -> new HashSet<>()).add(id);
        response.put("success", true);
        response.put("message", "收藏成功");
        return ResponseEntity.ok(response);
    }

    /**
     * 取消收藏
     */
    @PostMapping("/collection/remove/{id}")
    public ResponseEntity<Map<String, Object>> removeCollection(Authentication authentication, @PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();
        User user = getCurrentUser(authentication);
        if (user == null) {
            response.put("success", false);
            response.put("message", "用户未认证");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
        }

        USER_COLLECTIONS.computeIfAbsent(user.getId(), k -> new HashSet<>()).remove(id);
        response.put("success", true);
        response.put("message", "取消收藏成功");
        return ResponseEntity.ok(response);
    }

    private boolean overlapDisabilityTypes(String left, String right) {
        if (left == null || right == null) {
            return false;
        }
        String l = left.replace("[", "").replace("]", "").replace("\"", "");
        String r = right.replace("[", "").replace("]", "").replace("\"", "");
        String[] ls = l.split(",");
        String[] rs = r.split(",");
        Set<String> set = new HashSet<>();
        for (String item : ls) {
            if (!item.trim().isEmpty()) {
                set.add(item.trim());
            }
        }
        for (String item : rs) {
            if (set.contains(item.trim())) {
                return true;
            }
        }
        return false;
    }
}
