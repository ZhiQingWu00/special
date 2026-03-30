package com.example.volunteer.controller;

import com.example.volunteer.dto.WebUserCreateRequest;
import com.example.volunteer.mapper.RoleMapper;
import com.example.volunteer.model.Role;
import com.example.volunteer.model.User;
import com.example.volunteer.service.UserRoleService;
import com.example.volunteer.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * 后台用户管理控制器
 */
@RestController
@RequestMapping("/api/admin/user")
public class AdminUserController {

    private final UserService userService;
    private final UserRoleService userRoleService;
    private final RoleMapper roleMapper;

    private static final Set<String> WEB_MANAGE_ROLES = new HashSet<>(Set.of("SUPER_ADMIN", "OPS_ADMIN", "ADMIN"));
    private static final Set<String> WEB_ASSIGNABLE_ROLES = new HashSet<>(Set.of("SUPER_ADMIN", "OPS_ADMIN", "EDITOR"));

    @Autowired
    public AdminUserController(UserService userService, UserRoleService userRoleService, RoleMapper roleMapper) {
        this.userService = userService;
        this.userRoleService = userRoleService;
        this.roleMapper = roleMapper;
    }

    private String normalizeRoleCode(String codeOrName) {
        if (codeOrName == null) {
            return "";
        }
        String v = codeOrName.trim();
        if (v.equalsIgnoreCase("管理员") || v.equalsIgnoreCase("Admin")) {
            return "ADMIN";
        }
        if (v.equalsIgnoreCase("超级管理员")) {
            return "SUPER_ADMIN";
        }
        if (v.equalsIgnoreCase("运营管理员")) {
            return "OPS_ADMIN";
        }
        if (v.equalsIgnoreCase("内容编辑")) {
            return "EDITOR";
        }
        return v.toUpperCase(Locale.ROOT);
    }

    private User resolveCurrentUser(Authentication authentication) {
        if (authentication == null || authentication.getName() == null || authentication.getName().equals("anonymousUser")) {
            return null;
        }
        String identifier = authentication.getName();
        User user = userService.getByOpenid(identifier);
        if (user == null) {
            user = userService.getByUsername(identifier);
        }
        return user;
    }

    private boolean canManageWebUsers(User user) {
        if (user == null) {
            return false;
        }
        List<String> roles = userRoleService.getRolesByUserId(user.getId());
        for (String role : roles) {
            if (WEB_MANAGE_ROLES.contains(normalizeRoleCode(role))) {
                return true;
            }
        }
        return false;
    }

    @PostMapping("/admin-create")
    public ResponseEntity<Map<String, Object>> adminCreateWebUser(Authentication authentication, @RequestBody WebUserCreateRequest request) {
        Map<String, Object> response = new HashMap<>();
        try {
            User currentUser = resolveCurrentUser(authentication);
            if (!canManageWebUsers(currentUser)) {
                response.put("success", false);
                response.put("message", "没有创建后台账号的权限");
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);
            }

            if (request.getUsername() == null || request.getUsername().trim().isEmpty() ||
                    request.getPassword() == null || request.getPassword().trim().isEmpty()) {
                response.put("success", false);
                response.put("message", "用户名和密码不能为空");
                return ResponseEntity.badRequest().body(response);
            }

            if (userService.getByUsername(request.getUsername().trim()) != null) {
                response.put("success", false);
                response.put("message", "用户名已存在");
                return ResponseEntity.badRequest().body(response);
            }

            String targetRole = normalizeRoleCode(request.getRoleCode() == null ? "EDITOR" : request.getRoleCode());
            if (!WEB_ASSIGNABLE_ROLES.contains(targetRole)) {
                response.put("success", false);
                response.put("message", "不支持分配该角色");
                return ResponseEntity.badRequest().body(response);
            }

            Role role = roleMapper.getByCode(targetRole);
            if (role == null) {
                response.put("success", false);
                response.put("message", "目标角色不存在，请先初始化角色");
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
            }

            User newUser = new User();
            newUser.setUsername(request.getUsername().trim());
            newUser.setName(request.getName() != null && !request.getName().trim().isEmpty() ? request.getName().trim() : request.getUsername().trim());
            newUser.setPassword(request.getPassword());
            newUser.setCreateTime(LocalDateTime.now());
            newUser.setUpdateTime(LocalDateTime.now());
            userService.save(newUser);

            userRoleService.addUserRole(newUser.getId(), role.getId());

            response.put("success", true);
            response.put("message", "后台账号创建成功");
            Map<String, Object> data = new HashMap<>();
            data.put("id", newUser.getId());
            data.put("username", newUser.getUsername());
            data.put("roleCode", role.getCode());
            response.put("data", data);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "创建后台账号失败：" + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
}
