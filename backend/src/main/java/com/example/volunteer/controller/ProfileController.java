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
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

/**
 * 档案管理控制器，处理档案的增删改查请求
 */
@RestController
@RequestMapping({"/api/app/profile", "/api/admin/profile"})
public class ProfileController {

    private static final AtomicLong ASSOCIATION_ID_SEQ = new AtomicLong(1);
    private static final Map<Long, List<AssociationRecord>> PROFILE_ASSOCIATIONS = new ConcurrentHashMap<>();

    private final ProfileService profileService;
    private final UserService userService;

    @Autowired
    public ProfileController(ProfileService profileService, UserService userService) {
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

    /**
     * 获取当前用户的所有档案
     * @return 档案列表
     */
    @GetMapping
    public ResponseEntity<Map<String, Object>> getProfiles(Authentication authentication) {
        Map<String, Object> response = new HashMap<>();
        try {
            User currentUser = getCurrentUser(authentication);
            if (currentUser == null) {
                response.put("success", false);
                response.put("message", "用户未认证");
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
            }

            List<Profile> profiles = profileService.getByUserId(currentUser.getId());

            response.put("success", true);
            response.put("data", profiles);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "获取档案失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /**
     * 根据档案ID获取单个档案
     * @param id 档案ID
     * @return 档案信息
     */
    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getProfileById(Authentication authentication, @PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();
        try {
            User currentUser = getCurrentUser(authentication);
            if (currentUser == null) {
                response.put("success", false);
                response.put("message", "用户未认证");
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
            }

            // 获取档案
            Profile profile = profileService.getById(id);
            if (profile == null) {
                response.put("success", false);
                response.put("message", "档案不存在");
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
            }

            if (!currentUser.getId().equals(profile.getUserId())) {
                response.put("success", false);
                response.put("message", "无权访问该档案");
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);
            }

            response.put("success", true);
            response.put("data", profile);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "获取档案失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /**
     * 创建新档案
     * @param profile 档案信息
     * @return 创建后的档案
     */
    @PostMapping
    public ResponseEntity<Map<String, Object>> createProfile(Authentication authentication, @RequestBody Profile profile) {
        Map<String, Object> response = new HashMap<>();
        try {
            User currentUser = getCurrentUser(authentication);
            if (currentUser == null) {
                response.put("success", false);
                response.put("message", "用户未认证");
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
            }

            profile.setUserId(currentUser.getId());

            // 创建档案
            boolean success = profileService.createProfile(profile);
            if (!success) {
                response.put("success", false);
                response.put("message", "创建档案失败");
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
            }

            response.put("success", true);
            response.put("message", "创建档案成功");
            response.put("data", profile);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "创建档案失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /**
     * 更新档案信息
     * @param id 档案ID
     * @param profile 档案信息
     * @return 更新后的档案
     */
    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> updateProfile(Authentication authentication, @PathVariable Long id, @RequestBody Profile profile) {
        Map<String, Object> response = new HashMap<>();
        try {
            User currentUser = getCurrentUser(authentication);
            if (currentUser == null) {
                response.put("success", false);
                response.put("message", "用户未认证");
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
            }

            // 获取原档案
            Profile oldProfile = profileService.getById(id);
            if (oldProfile == null) {
                response.put("success", false);
                response.put("message", "档案不存在");
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
            }

            if (!currentUser.getId().equals(oldProfile.getUserId())) {
                response.put("success", false);
                response.put("message", "无权修改该档案");
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);
            }

            profile.setId(id);
            profile.setUserId(oldProfile.getUserId());

            // 更新档案
            boolean success = profileService.updateProfile(profile);
            if (!success) {
                response.put("success", false);
                response.put("message", "更新档案失败");
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
            }

            // 获取更新后的档案
            Profile updatedProfile = profileService.getById(id);

            response.put("success", true);
            response.put("message", "更新档案成功");
            response.put("data", updatedProfile);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "更新档案失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /**
     * 删除档案
     * @param id 档案ID
     * @return 删除结果
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> deleteProfile(Authentication authentication, @PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();
        try {
            User currentUser = getCurrentUser(authentication);
            if (currentUser == null) {
                response.put("success", false);
                response.put("message", "用户未认证");
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
            }

            // 获取原档案
            Profile profile = profileService.getById(id);
            if (profile == null) {
                response.put("success", false);
                response.put("message", "档案不存在");
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
            }

            if (!currentUser.getId().equals(profile.getUserId())) {
                response.put("success", false);
                response.put("message", "无权删除该档案");
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);
            }

            // 删除档案
            boolean success = profileService.deleteProfile(id);
            if (!success) {
                response.put("success", false);
                response.put("message", "删除档案失败");
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
            }

            response.put("success", true);
            response.put("message", "删除档案成功");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "删除档案失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /**
     * 搜索档案（用于关联）
     */
    @GetMapping("/search")
    public ResponseEntity<Map<String, Object>> searchProfiles(
            Authentication authentication,
            @RequestParam(required = false, defaultValue = "") String keyword,
            @RequestParam(required = false) Long excludeId) {
        Map<String, Object> response = new HashMap<>();
        try {
            User currentUser = getCurrentUser(authentication);
            if (currentUser == null) {
                response.put("success", false);
                response.put("message", "用户未认证");
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
            }

            String kw = keyword == null ? "" : keyword.trim().toLowerCase();
            List<Profile> profiles = profileService.getByUserId(currentUser.getId());
            List<Profile> result = profiles.stream()
                    .filter(p -> excludeId == null || !excludeId.equals(p.getId()))
                    .filter(p -> kw.isEmpty()
                            || (p.getChildName() != null && p.getChildName().toLowerCase().contains(kw))
                            || (p.getRemark() != null && p.getRemark().toLowerCase().contains(kw)))
                    .collect(Collectors.toList());

            response.put("success", true);
            response.put("data", result);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "搜索档案失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /**
     * 获取某档案的关联档案列表
     */
    @GetMapping("/associated/{id}")
    public ResponseEntity<Map<String, Object>> getAssociatedProfiles(Authentication authentication, @PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();
        try {
            User currentUser = getCurrentUser(authentication);
            if (currentUser == null) {
                response.put("success", false);
                response.put("message", "用户未认证");
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
            }

            Profile ownerProfile = profileService.getById(id);
            if (ownerProfile == null || !currentUser.getId().equals(ownerProfile.getUserId())) {
                response.put("success", false);
                response.put("message", "无权访问关联档案");
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);
            }

            List<AssociationRecord> list = PROFILE_ASSOCIATIONS.getOrDefault(id, new ArrayList<>());
            List<Map<String, Object>> data = list.stream().map(record -> {
                Map<String, Object> item = new HashMap<>();
                item.put("id", record.getAssociationId());
                item.put("sourceId", record.getSourceId());
                item.put("targetId", record.getTargetId());
                item.put("relation", record.getRelation());

                Profile targetProfile = profileService.getById(record.getTargetId());
                if (targetProfile != null) {
                    item.put("targetProfile", targetProfile);
                    item.put("targetName", targetProfile.getChildName());
                }
                return item;
            }).collect(Collectors.toList());

            response.put("success", true);
            response.put("data", data);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "获取关联档案失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /**
     * 创建档案关联
     */
    @PostMapping("/associate")
    public ResponseEntity<Map<String, Object>> associateProfiles(Authentication authentication, @RequestBody Map<String, Object> body) {
        Map<String, Object> response = new HashMap<>();
        try {
            User currentUser = getCurrentUser(authentication);
            if (currentUser == null) {
                response.put("success", false);
                response.put("message", "用户未认证");
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
            }

            Long sourceId = toLong(body.get("sourceId"));
            Long targetId = toLong(body.get("targetId"));
            String relation = body.get("relation") == null ? "" : String.valueOf(body.get("relation")).trim();

            if (sourceId == null || targetId == null || relation.isEmpty()) {
                response.put("success", false);
                response.put("message", "参数不完整");
                return ResponseEntity.badRequest().body(response);
            }

            Profile source = profileService.getById(sourceId);
            Profile target = profileService.getById(targetId);
            if (source == null || target == null || !currentUser.getId().equals(source.getUserId()) || !currentUser.getId().equals(target.getUserId())) {
                response.put("success", false);
                response.put("message", "档案不存在或无权限");
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);
            }

            List<AssociationRecord> list = PROFILE_ASSOCIATIONS.computeIfAbsent(sourceId, k -> new ArrayList<>());
            boolean exists = list.stream().anyMatch(r -> r.getTargetId().equals(targetId));
            if (!exists) {
                AssociationRecord record = new AssociationRecord();
                record.setAssociationId(ASSOCIATION_ID_SEQ.getAndIncrement());
                record.setSourceId(sourceId);
                record.setTargetId(targetId);
                record.setRelation(relation);
                list.add(record);
            }

            response.put("success", true);
            response.put("message", "关联成功");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "关联失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /**
     * 删除关联记录
     */
    @DeleteMapping("/associate/{associationId}")
    public ResponseEntity<Map<String, Object>> removeAssociation(Authentication authentication, @PathVariable Long associationId) {
        Map<String, Object> response = new HashMap<>();
        try {
            User currentUser = getCurrentUser(authentication);
            if (currentUser == null) {
                response.put("success", false);
                response.put("message", "用户未认证");
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
            }

            boolean removed = false;
            for (Map.Entry<Long, List<AssociationRecord>> entry : PROFILE_ASSOCIATIONS.entrySet()) {
                Long sourceId = entry.getKey();
                Profile source = profileService.getById(sourceId);
                if (source == null || !currentUser.getId().equals(source.getUserId())) {
                    continue;
                }
                List<AssociationRecord> list = entry.getValue();
                removed = list.removeIf(r -> associationId.equals(r.getAssociationId()));
                if (removed) {
                    break;
                }
            }

            if (!removed) {
                response.put("success", false);
                response.put("message", "关联记录不存在");
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
            }

            response.put("success", true);
            response.put("message", "移除关联成功");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "移除关联失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    private Long toLong(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof Number) {
            return ((Number) value).longValue();
        }
        try {
            return Long.parseLong(String.valueOf(value));
        } catch (Exception e) {
            return null;
        }
    }

    private static class AssociationRecord {
        private Long associationId;
        private Long sourceId;
        private Long targetId;
        private String relation;

        public Long getAssociationId() {
            return associationId;
        }

        public void setAssociationId(Long associationId) {
            this.associationId = associationId;
        }

        public Long getSourceId() {
            return sourceId;
        }

        public void setSourceId(Long sourceId) {
            this.sourceId = sourceId;
        }

        public Long getTargetId() {
            return targetId;
        }

        public void setTargetId(Long targetId) {
            this.targetId = targetId;
        }

        public String getRelation() {
            return relation;
        }

        public void setRelation(String relation) {
            this.relation = relation;
        }
    }
}
