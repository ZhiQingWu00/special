package com.example.volunteer.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.volunteer.mapper.ServiceLogMapper;
import com.example.volunteer.mapper.ProfileMapper;
import com.example.volunteer.model.ServiceLog;
import com.example.volunteer.model.Profile;
import com.example.volunteer.service.ServiceLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.stream.Collectors;

/**
 * 服务日志服务实现类
 */
@Service
public class ServiceLogServiceImpl extends ServiceImpl<ServiceLogMapper, ServiceLog> implements ServiceLogService {
    
    @Autowired
    private ProfileMapper profileMapper;
    
    // 分页查询实现
    @Override
    public IPage<ServiceLog> getAllServiceLogs(Page<ServiceLog> page) {
        IPage<ServiceLog> serviceLogPage = baseMapper.selectPage(page, new QueryWrapper<ServiceLog>().orderByDesc("create_time"));
        // 关联profile信息
        associateProfileInfo(serviceLogPage);
        return serviceLogPage;
    }
    
    @Override
    public IPage<ServiceLog> getServiceLogsByUserId(Page<ServiceLog> page, Long userId) {
        IPage<ServiceLog> serviceLogPage = baseMapper.selectPage(page, new QueryWrapper<ServiceLog>()
                .eq("user_id", userId)
                .orderByDesc("create_time"));
        // 关联profile信息
        associateProfileInfo(serviceLogPage);
        return serviceLogPage;
    }
    
    @Override
    public IPage<ServiceLog> getServiceLogsByProfileId(Page<ServiceLog> page, Long profileId) {
        IPage<ServiceLog> serviceLogPage = baseMapper.selectPage(page, new QueryWrapper<ServiceLog>()
                .eq("profile_id", profileId)
                .orderByDesc("create_time"));
        // 关联profile信息
        associateProfileInfo(serviceLogPage);
        return serviceLogPage;
    }
    
    @Override
    public IPage<ServiceLog> getServiceLogsByUserIdAndProfileId(Page<ServiceLog> page, Long userId, Long profileId) {
        IPage<ServiceLog> serviceLogPage = baseMapper.selectPage(page, new QueryWrapper<ServiceLog>()
                .eq("user_id", userId)
                .eq("profile_id", profileId)
                .orderByDesc("create_time"));
        // 关联profile信息
        associateProfileInfo(serviceLogPage);
        return serviceLogPage;
    }
    
    @Override
    public IPage<ServiceLog> getServiceLogsByDateRange(Page<ServiceLog> page, Long userId, LocalDate startDate, LocalDate endDate) {
        IPage<ServiceLog> serviceLogPage = baseMapper.selectPage(page, new QueryWrapper<ServiceLog>()
                .eq("user_id", userId)
                .between("service_date", startDate, endDate)
                .orderByDesc("create_time"));
        // 关联profile信息
        associateProfileInfo(serviceLogPage);
        return serviceLogPage;
    }
    
    // 原有方法兼容实现
    @Override
    public List<ServiceLog> getAllServiceLogs() {
        List<ServiceLog> logs = baseMapper.selectList(new QueryWrapper<ServiceLog>().orderByDesc("create_time"));
        // 关联profile信息
        associateProfileInfo(logs);
        return logs;
    }
    
    @Override
    public List<ServiceLog> getServiceLogsByUserId(Long userId) {
        List<ServiceLog> logs = baseMapper.selectList(new QueryWrapper<ServiceLog>()
                .eq("user_id", userId)
                .orderByDesc("create_time"));
        // 关联profile信息
        associateProfileInfo(logs);
        return logs;
    }
    
    @Override
    public List<ServiceLog> getServiceLogsByProfileId(Long profileId) {
        List<ServiceLog> logs = baseMapper.selectList(new QueryWrapper<ServiceLog>()
                .eq("profile_id", profileId)
                .orderByDesc("create_time"));
        // 关联profile信息
        associateProfileInfo(logs);
        return logs;
    }
    
    @Override
    public List<ServiceLog> getServiceLogsByUserIdAndProfileId(Long userId, Long profileId) {
        List<ServiceLog> logs = baseMapper.selectList(new QueryWrapper<ServiceLog>()
                .eq("user_id", userId)
                .eq("profile_id", profileId)
                .orderByDesc("create_time"));
        // 关联profile信息
        associateProfileInfo(logs);
        return logs;
    }
    
    @Override
    public List<ServiceLog> getServiceLogsByDateRange(Long userId, LocalDate startDate, LocalDate endDate) {
        List<ServiceLog> logs = baseMapper.selectList(new QueryWrapper<ServiceLog>()
                .eq("user_id", userId)
                .between("service_date", startDate, endDate)
                .orderByDesc("create_time"));
        // 关联profile信息
        associateProfileInfo(logs);
        return logs;
    }
    
    /**
     * 关联档案信息到服务日志列表
     */
    private void associateProfileInfo(List<ServiceLog> logs) {
        if (logs.isEmpty()) {
            return;
        }
        
        // 获取所有profileId
        List<Long> profileIds = logs.stream()
                .map(ServiceLog::getProfileId)
                .distinct()
                .collect(Collectors.toList());
        
        // 批量查询profile信息
        List<Profile> profiles = profileMapper.selectBatchIds(profileIds);
        
        // 构建profileId到profile的映射
        Map<Long, Profile> profileMap = profiles.stream()
                .collect(Collectors.toMap(Profile::getId, profile -> profile));
        
        // 为每个日志添加profile信息
        logs.forEach(log -> {
            Profile profile = profileMap.get(log.getProfileId());
            if (profile != null) {
                // 可以根据需要添加profile信息到日志中
                // 这里可以考虑使用VO对象或Map来返回关联信息
            }
        });
    }
    
    /**
     * 关联档案信息到服务日志分页结果
     */
    private void associateProfileInfo(IPage<ServiceLog> serviceLogPage) {
        associateProfileInfo(serviceLogPage.getRecords());
    }
    
    @Override
    public ServiceLog createServiceLog(ServiceLog serviceLog) {
        // 确保所有必填字段都有值，添加默认值
        if (serviceLog.getActivities() == null) {
            serviceLog.setActivities("");
        }
        if (serviceLog.getPositiveBehaviors() == null) {
            serviceLog.setPositiveBehaviors("");
        }
        if (serviceLog.getChallenges() == null) {
            serviceLog.setChallenges("");
        }
        if (serviceLog.getReflections() == null) {
            serviceLog.setReflections("");
        }
        // 设置nextPlans和serviceHours的默认值
        if (serviceLog.getNextPlans() == null) {
            serviceLog.setNextPlans("");
        }
        if (serviceLog.getServiceHours() == null) {
            serviceLog.setServiceHours(0.0);
        }
        
        serviceLog.setCreateTime(LocalDateTime.now());
        serviceLog.setUpdateTime(LocalDateTime.now());
        
        // 使用save方法插入记录
        save(serviceLog);
        return serviceLog;
    }
    
    @Override
    public ServiceLog updateServiceLog(ServiceLog serviceLog) {
        serviceLog.setUpdateTime(LocalDateTime.now());
        updateById(serviceLog);
        return serviceLog;
    }
    
    @Override
    public boolean deleteServiceLog(Long id) {
        return removeById(id);
    }
}
