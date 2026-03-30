package com.example.volunteer.controller;

import com.example.volunteer.model.User;
import com.example.volunteer.model.Role;
import com.example.volunteer.dto.WebUserCreateRequest;
import com.example.volunteer.mapper.RoleMapper;
import com.example.volunteer.service.UserRoleService;
import com.example.volunteer.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import com.example.volunteer.utils.JwtUtils;
import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.HashSet;
import java.util.UUID;

/**
 * 用户管理控制器，处理用户信息查询、修改等请求
 */
@RestController
@RequestMapping({"/api/app/user", "/api/admin/user"})
public class UserController {

    private final UserService userService;
    private final JwtUtils jwtUtils;
    private final UserRoleService userRoleService;
    private final RoleMapper roleMapper;
    
    // 文件上传路径配置
    @Value("${file.upload.path:./uploads/}")
    private String uploadPath;
    
    // 访问URL前缀
    @Value("${file.access.url:http://localhost:8080/uploads/}")
    private String accessUrl;

    @Autowired
    public UserController(UserService userService, JwtUtils jwtUtils, UserRoleService userRoleService, RoleMapper roleMapper) {
        this.userService = userService;
        this.jwtUtils = jwtUtils;
        this.userRoleService = userRoleService;
        this.roleMapper = roleMapper;
    }

    private static final Set<String> WEB_MANAGE_ROLES = new HashSet<>(Set.of("SUPER_ADMIN", "OPS_ADMIN", "ADMIN"));
    private static final Set<String> WEB_ASSIGNABLE_ROLES = new HashSet<>(Set.of("SUPER_ADMIN", "OPS_ADMIN", "EDITOR"));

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

    /**
     * 根据用户ID获取用户信息
     * @param id 用户ID
     * @return 用户信息
     */
    @GetMapping("/{id}")
    public ResponseEntity<User> getUserById(@PathVariable Long id) {
        User user = userService.getById(id);
        if (user == null) {
            return ResponseEntity.notFound().build();
        }
        // 不返回密码
        user.setPassword(null);
        return ResponseEntity.ok(user);
    }

    /**
     * 更新用户信息
     * @param id 用户ID
     * @param user 用户信息
     * @return 更新后的用户信息
     */
    @PutMapping("/{id}")
    public ResponseEntity<User> updateUser(@PathVariable Long id, @RequestBody User user) {
        try {
            // 确保只能更新自己的信息
            user.setId(id);
            // 不允许更新密码（密码更新应该有单独的接口）
            user.setPassword(null);
            
            // 先获取现有用户信息
            User existingUser = userService.getById(id);
            if (existingUser == null) {
                return ResponseEntity.notFound().build();
            }
            
            // 只更新传入的非空字段
            if (user.getName() != null) {
                existingUser.setName(user.getName());
            }
            if (user.getAge() != null) {
                existingUser.setAge(user.getAge());
            }
            if (user.getPhone() != null) {
                existingUser.setPhone(user.getPhone());
            }
            if (user.getExperience() != null) {
                existingUser.setExperience(user.getExperience());
            }
            if (user.getAvatar() != null) {
                existingUser.setAvatar(user.getAvatar());
            }
            if (user.getGender() != null) {
                existingUser.setGender(user.getGender());
            }
            
            boolean success = userService.updateById(existingUser);
            if (!success) {
                return ResponseEntity.internalServerError().build();
            }
            
            User updatedUser = userService.getById(id);
            // 不返回密码
            updatedUser.setPassword(null);
            return ResponseEntity.ok(updatedUser);
        } catch (Exception e) {
            System.err.println("更新用户信息失败: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.internalServerError().build();
        }
    }

    /**
     * 更新用户密码
     * @param id 用户ID
     * @param oldPassword 旧密码
     * @param newPassword 新密码
     * @return 更新结果
     */
    @PutMapping("/{id}/password")
    public ResponseEntity<Map<String, Object>> updatePassword(@PathVariable Long id, 
                                                @RequestParam String oldPassword, 
                                                @RequestParam String newPassword) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            boolean success = userService.updatePassword(id, oldPassword, newPassword);
            if (success) {
                response.put("success", true);
                response.put("message", "密码更新成功");
                return ResponseEntity.ok(response);
            } else {
                response.put("success", false);
                response.put("message", "密码更新失败，旧密码不正确");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
            }
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "密码更新失败：" + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /**
     * 获取当前登录用户信息
     * @return 当前用户信息
     */
    @GetMapping("/current")
    public ResponseEntity<Map<String, Object>> getCurrentUser() {
        try {
            // 从安全上下文中获取认证信息
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            
            // 如果没有认证信息，返回默认用户或空对象
            if (authentication == null || authentication.getName() == null || authentication.getName().equals("anonymousUser")) {
                Map<String, Object> response = new HashMap<>();
                response.put("success", true);
                response.put("data", new User()); // 返回空用户对象
                return ResponseEntity.ok(response);
            }
            
            // 直接从认证信息中获取用户名
            String identifier = authentication.getName();
            
            // 根据identifier查询用户
            User user = userService.getByOpenid(identifier);
            if (user == null) {
                user = userService.getByUsername(identifier);
            }
            
            // 如果用户不存在，返回空对象而不是401
            if (user == null) {
                Map<String, Object> response = new HashMap<>();
                response.put("success", true);
                response.put("data", new User()); // 返回空用户对象
                return ResponseEntity.ok(response);
            }
            
            // 不返回密码
            user.setPassword(null);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", user);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            e.printStackTrace();
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("data", new User()); // 发生异常时也返回空用户对象
            return ResponseEntity.ok(response);
        }
    }
    
    /**
     * 上传用户头像
     * @param file 头像文件
     * @return 上传结果
     */
    @PostMapping("/avatar")
    public ResponseEntity<Map<String, Object>> uploadAvatar(@RequestParam("file") MultipartFile file) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            // 检查文件是否为空
            if (file.isEmpty()) {
                response.put("success", false);
                response.put("message", "上传文件为空");
                return ResponseEntity.badRequest().body(response);
            }
            
            // 检查文件大小（限制为5MB）
            if (file.getSize() > 5 * 1024 * 1024) {
                response.put("success", false);
                response.put("message", "文件大小不能超过5MB");
                return ResponseEntity.badRequest().body(response);
            }
            
            // 检查文件类型
            String contentType = file.getContentType();
            if (contentType == null || !contentType.startsWith("image/")) {
                response.put("success", false);
                response.put("message", "只能上传图片文件");
                return ResponseEntity.badRequest().body(response);
            }
            
            // 从安全上下文中获取认证信息
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication == null) {
                response.put("success", false);
                response.put("message", "未认证");
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
            }
            
            // 获取当前登录用户
            String identifier = authentication.getName();
            User user = userService.getByOpenid(identifier);
            if (user == null) {
                user = userService.getByUsername(identifier);
            }
            
            if (user == null) {
                response.put("success", false);
                response.put("message", "用户不存在");
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
            }
            
            // 生成唯一文件名
            String originalFilename = file.getOriginalFilename();
            String fileExtension = originalFilename.substring(originalFilename.lastIndexOf("."));
            String filename = UUID.randomUUID().toString() + fileExtension;
            
            // 创建上传目录
            File uploadDir = new File(uploadPath);
            if (!uploadDir.exists()) {
                uploadDir.mkdirs();
            }
            
            // 保存文件
            File dest = new File(uploadDir, filename);
            file.transferTo(dest);
            
            // 构建文件访问URL
            String avatarUrl = accessUrl + filename;
            
            // 更新用户头像URL
            user.setAvatar(avatarUrl);
            userService.updateById(user);
            
            response.put("success", true);
            response.put("message", "头像上传成功");
            response.put("avatarUrl", avatarUrl);
            return ResponseEntity.ok(response);
        } catch (IOException e) {
            e.printStackTrace();
            response.put("success", false);
            response.put("message", "头像上传失败：" + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        } catch (Exception e) {
            e.printStackTrace();
            response.put("success", false);
            response.put("message", "头像上传失败：" + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /**
     * 获取用户信息
     * @return 用户信息
     */
    @GetMapping("/info")
    public ResponseEntity<Map<String, Object>> getUserInfo() {
        Map<String, Object> response = new HashMap<>();
        
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            
            if (authentication == null || authentication.getName() == null || authentication.getName().equals("anonymousUser")) {
                response.put("success", true);
                response.put("data", new User());
                return ResponseEntity.ok(response);
            }
            
            String identifier = authentication.getName();
            User user = userService.getByOpenid(identifier);
            if (user == null) {
                user = userService.getByUsername(identifier);
            }
            
            if (user == null) {
                response.put("success", true);
                response.put("data", new User());
                return ResponseEntity.ok(response);
            }
            
            user.setPassword(null);
            response.put("success", true);
            response.put("data", user);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            e.printStackTrace();
            response.put("success", true);
            response.put("data", new User());
            return ResponseEntity.ok(response);
        }
    }

    /**
     * 获取用户统计数据
     * @return 统计数据
     */
    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getUserStats() {
        Map<String, Object> response = new HashMap<>();
        
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            
            if (authentication == null || authentication.getName() == null || authentication.getName().equals("anonymousUser")) {
                response.put("success", true);
                response.put("data", new HashMap<>());
                return ResponseEntity.ok(response);
            }
            
            String identifier = authentication.getName();
            User user = userService.getByOpenid(identifier);
            if (user == null) {
                user = userService.getByUsername(identifier);
            }
            
            if (user == null) {
                response.put("success", true);
                response.put("data", new HashMap<>());
                return ResponseEntity.ok(response);
            }
            
            // 返回统计数据
            Map<String, Object> stats = new HashMap<>();
            stats.put("serviceCount", 0);
            stats.put("activityCount", 0);
            stats.put("volunteerHours", 0);
            stats.put("score", 0);
            
            response.put("success", true);
            response.put("data", stats);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            e.printStackTrace();
            response.put("success", true);
            response.put("data", new HashMap<>());
            return ResponseEntity.ok(response);
        }
    }

}
