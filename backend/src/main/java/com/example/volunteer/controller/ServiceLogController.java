package com.example.volunteer.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.volunteer.mapper.ProfileMapper;
import com.example.volunteer.model.ServiceLog;
import com.example.volunteer.model.Profile;
import com.example.volunteer.model.User;
import com.example.volunteer.service.ServiceLogService;
import com.example.volunteer.service.UserService;
import com.example.volunteer.vo.ServiceLogVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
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
import java.util.stream.Collectors;

/**
 * 服务日志控制器，处理服务日志相关的API请求
 */
@RestController
@RequestMapping({"/api/app/logs", "/api/admin/logs"})
public class ServiceLogController {

    private final ServiceLogService serviceLogService;
    private final UserService userService;
    private final ProfileMapper profileMapper;

    @Autowired
    public ServiceLogController(ServiceLogService serviceLogService, UserService userService, ProfileMapper profileMapper) {
        this.serviceLogService = serviceLogService;
        this.userService = userService;
        this.profileMapper = profileMapper;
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
     * 将ServiceLog转换为ServiceLogVO，添加profileName字段
     */
    private ServiceLogVO convertToServiceLogVO(ServiceLog serviceLog) {
        ServiceLogVO vo = new ServiceLogVO();
        vo.setId(serviceLog.getId());
        vo.setProfileId(serviceLog.getProfileId());
        vo.setServiceDate(serviceLog.getServiceDate());
        vo.setActivities(serviceLog.getActivities());
        vo.setPositiveBehaviors(serviceLog.getPositiveBehaviors());
        vo.setChallenges(serviceLog.getChallenges());
        vo.setReflections(serviceLog.getReflections());
        vo.setNextPlans(serviceLog.getNextPlans());
        vo.setServiceHours(serviceLog.getServiceHours());
        vo.setCreateTime(serviceLog.getCreateTime());
        
        // 添加profileName
        Profile profile = profileMapper.selectById(serviceLog.getProfileId());
        if (profile != null) {
            vo.setProfileName(profile.getChildName());
        }
        
        return vo;
    }
    
    /**
     * 将ServiceLog列表转换为ServiceLogVO列表
     */
    private List<ServiceLogVO> convertToServiceLogVOList(List<ServiceLog> serviceLogs) {
        return serviceLogs.stream()
                .map(this::convertToServiceLogVO)
                .collect(Collectors.toList());
    }

    /**
     * 获取所有服务日志（分页）
     * @param pageNum 页码，默认1
     * @param pageSize 每页大小，默认10
     * @return 分页服务日志列表
     */
    @GetMapping
    public ResponseEntity<Map<String, Object>> getAllServiceLogs(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        Page<ServiceLog> page = new Page<>(pageNum, pageSize);
        IPage<ServiceLog> serviceLogPage = serviceLogService.getAllServiceLogs(page);
        
        // 转换为VO列表
        List<ServiceLogVO> serviceLogVOList = convertToServiceLogVOList(serviceLogPage.getRecords());
        
        Map<String, Object> response = new HashMap<>();
        response.put("data", serviceLogVOList);
        response.put("total", serviceLogPage.getTotal());
        response.put("pageNum", serviceLogPage.getCurrent());
        response.put("pageSize", serviceLogPage.getSize());
        response.put("pages", serviceLogPage.getPages());
        
        return ResponseEntity.ok(response);
    }

    /**
     * 获取当前用户的所有服务日志（分页）
     * @param authentication 认证信息
     * @param pageNum 页码，默认1
     * @param pageSize 每页大小，默认10
     * @return 分页服务日志列表
     */
    @GetMapping("/user")
    public ResponseEntity<Map<String, Object>> getCurrentUserServiceLogs(
            Authentication authentication,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        try {
            User currentUser = getCurrentUser(authentication);
            if (currentUser == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
            }
            Long userId = currentUser.getId();
            
            // 使用用户ID和分页参数获取服务日志
            Page<ServiceLog> page = new Page<>(pageNum, pageSize);
            IPage<ServiceLog> serviceLogPage = serviceLogService.getServiceLogsByUserId(page, userId);
            
            // 转换为VO列表
            List<ServiceLogVO> serviceLogVOList = convertToServiceLogVOList(serviceLogPage.getRecords());
            
            Map<String, Object> response = new HashMap<>();
            response.put("data", serviceLogVOList);
            
            // 使用实际的总记录数
            long total = serviceLogPage.getTotal();
            // 计算总页数
            int totalPages = (int) Math.ceil((double) total / pageSize);
            
            response.put("total", total);
            response.put("pageNum", pageNum);
            response.put("pageSize", pageSize);
            response.put("pages", totalPages);
            
            // 获取当前页记录数
            int currentPageSize = serviceLogVOList.size();
            System.out.println("返回服务日志数量: " + currentPageSize + "，pageNum: " + pageNum + "，pageSize: " + pageSize + "，pages: " + totalPages);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            // 捕获异常，返回错误信息
            System.err.println("获取当前用户服务日志失败: " + e.getMessage());
            e.printStackTrace();
            return createEmptyResponse(pageNum, pageSize);
        }
    }
    
    /**
     * 创建空响应
     */
    private ResponseEntity<Map<String, Object>> createEmptyResponse(Integer pageNum, Integer pageSize) {
        Map<String, Object> response = new HashMap<>();
        response.put("data", new ArrayList<ServiceLogVO>());
        response.put("total", 0);
        response.put("pageNum", pageNum);
        response.put("pageSize", pageSize);
        response.put("pages", 0);
        return ResponseEntity.ok(response);
    }

    /**
     * 根据档案ID获取服务日志（分页）
     * @param profileId 档案ID
     * @param pageNum 页码，默认1
     * @param pageSize 每页大小，默认10
     * @return 分页服务日志列表
     */
    @GetMapping("/profile/{profileId}")
    public ResponseEntity<Map<String, Object>> getServiceLogsByProfileId(
            @PathVariable Long profileId,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        Page<ServiceLog> page = new Page<>(pageNum, pageSize);
        IPage<ServiceLog> serviceLogPage = serviceLogService.getServiceLogsByProfileId(page, profileId);
        
        // 转换为VO列表
        List<ServiceLogVO> serviceLogVOList = convertToServiceLogVOList(serviceLogPage.getRecords());
        
        Map<String, Object> response = new HashMap<>();
        response.put("data", serviceLogVOList);
        response.put("total", serviceLogPage.getTotal());
        response.put("pageNum", serviceLogPage.getCurrent());
        response.put("pageSize", serviceLogPage.getSize());
        response.put("pages", serviceLogPage.getPages());
        
        return ResponseEntity.ok(response);
    }

    /**
     * 根据用户ID和档案ID获取服务日志（分页）
     * @param authentication 认证信息
     * @param profileId 档案ID
     * @param pageNum 页码，默认1
     * @param pageSize 每页大小，默认10
     * @return 分页服务日志列表
     */
    @GetMapping("/user/profile/{profileId}")
    public ResponseEntity<Map<String, Object>> getServiceLogsByUserIdAndProfileId(
            Authentication authentication,
            @PathVariable Long profileId,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        User user = getCurrentUser(authentication);
        if (user == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        
        // 使用用户ID、档案ID和分页参数获取服务日志
        Page<ServiceLog> page = new Page<>(pageNum, pageSize);
        IPage<ServiceLog> serviceLogPage = serviceLogService.getServiceLogsByUserIdAndProfileId(page, user.getId(), profileId);
        
        // 转换为VO列表
        List<ServiceLogVO> serviceLogVOList = convertToServiceLogVOList(serviceLogPage.getRecords());
        
        Map<String, Object> response = new HashMap<>();
        response.put("data", serviceLogVOList);
        response.put("total", serviceLogPage.getTotal());
        response.put("pageNum", serviceLogPage.getCurrent());
        response.put("pageSize", serviceLogPage.getSize());
        response.put("pages", serviceLogPage.getPages());
        
        return ResponseEntity.ok(response);
    }

    /**
     * 根据日期范围获取服务日志（分页）
     * @param authentication 认证信息
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @param pageNum 页码，默认1
     * @param pageSize 每页大小，默认10
     * @return 分页服务日志列表
     */
    @GetMapping("/date-range")
    public ResponseEntity<Map<String, Object>> getServiceLogsByDateRange(
            Authentication authentication,
            @RequestParam("startDate") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam("endDate") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        User user = getCurrentUser(authentication);
        if (user == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        
        // 使用用户ID、日期范围和分页参数获取服务日志
        Page<ServiceLog> page = new Page<>(pageNum, pageSize);
        IPage<ServiceLog> serviceLogPage = serviceLogService.getServiceLogsByDateRange(page, user.getId(), startDate, endDate);
        
        // 转换为VO列表
        List<ServiceLogVO> serviceLogVOList = convertToServiceLogVOList(serviceLogPage.getRecords());
        
        Map<String, Object> response = new HashMap<>();
        response.put("data", serviceLogVOList);
        response.put("total", serviceLogPage.getTotal());
        response.put("pageNum", serviceLogPage.getCurrent());
        response.put("pageSize", serviceLogPage.getSize());
        response.put("pages", serviceLogPage.getPages());
        
        return ResponseEntity.ok(response);
    }

    /**
     * 根据ID获取服务日志
     * @param id 服务日志ID
     * @return 服务日志
     */
    @GetMapping("/{id}")
    public ResponseEntity<ServiceLogVO> getServiceLogById(@PathVariable Long id) {
        ServiceLog serviceLog = serviceLogService.getById(id);
        if (serviceLog == null) {
            return ResponseEntity.notFound().build();
        }
        // 转换为VO对象
        ServiceLogVO serviceLogVO = convertToServiceLogVO(serviceLog);
        return ResponseEntity.ok(serviceLogVO);
    }

    /**
     * 创建服务日志
     * @param serviceLog 服务日志对象
     * @return 创建的服务日志
     */
    @PostMapping
    public ResponseEntity<Map<String, Object>> createServiceLog(Authentication authentication, @RequestBody ServiceLog serviceLog) {
        try {
            User currentUser = getCurrentUser(authentication);
            if (currentUser == null) {
                Map<String, Object> response = new java.util.HashMap<>();
                response.put("success", false);
                response.put("message", "用户未认证");
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
            }

            // 添加详细日志
            System.out.println("收到创建服务日志请求，serviceLog: " + serviceLog);

            serviceLog.setUserId(currentUser.getId());
            
            // 设置创建时间和更新时间
            serviceLog.setCreateTime(java.time.LocalDateTime.now());
            serviceLog.setUpdateTime(java.time.LocalDateTime.now());
            
            System.out.println("准备保存服务日志: " + serviceLog);
            ServiceLog createdServiceLog = serviceLogService.createServiceLog(serviceLog);
            System.out.println("服务日志创建成功: " + createdServiceLog);
            
            // 返回成功响应
            Map<String, Object> response = new java.util.HashMap<>();
            response.put("success", true);
            response.put("message", "服务日志创建成功");
            response.put("data", createdServiceLog);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (Exception e) {
            // 捕获所有异常，返回错误信息
            System.err.println("创建服务日志失败: " + e.getMessage());
            e.printStackTrace();
            
            // 返回错误响应
            Map<String, Object> response = new java.util.HashMap<>();
            response.put("success", false);
            response.put("message", "服务日志创建失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /**
     * 更新服务日志
     * @param id 服务日志ID
     * @param serviceLog 服务日志对象
     * @return 更新后的服务日志
     */
    @PutMapping("/{id}")
    public ResponseEntity<ServiceLog> updateServiceLog(@PathVariable Long id, @RequestBody ServiceLog serviceLog) {
        // 检查服务日志是否存在
        ServiceLog existingServiceLog = serviceLogService.getById(id);
        if (existingServiceLog == null) {
            return ResponseEntity.notFound().build();
        }
        // 设置ID，确保更新的是指定的服务日志
        serviceLog.setId(id);
        ServiceLog updatedServiceLog = serviceLogService.updateServiceLog(serviceLog);
        return ResponseEntity.ok(updatedServiceLog);
    }

    /**
     * 删除服务日志
     * @param id 服务日志ID
     * @return 删除结果
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteServiceLog(@PathVariable Long id) {
        // 检查服务日志是否存在
        ServiceLog existingServiceLog = serviceLogService.getById(id);
        if (existingServiceLog == null) {
            return ResponseEntity.notFound().build();
        }
        boolean deleted = serviceLogService.deleteServiceLog(id);
        if (deleted) {
            return ResponseEntity.noContent().build();
        } else {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}
