package com.example.volunteer.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.example.volunteer.model.ServiceLog;
import java.time.LocalDate;
import java.util.List;

/**
 * 服务日志服务接口
 */
public interface ServiceLogService extends IService<ServiceLog> {
    
    /**
     * 获取所有服务日志（分页）
     * @param page 分页对象
     * @return 分页服务日志列表
     */
    IPage<ServiceLog> getAllServiceLogs(Page<ServiceLog> page);
    
    /**
     * 根据用户ID获取服务日志（分页）
     * @param page 分页对象
     * @param userId 用户ID
     * @return 分页服务日志列表
     */
    IPage<ServiceLog> getServiceLogsByUserId(Page<ServiceLog> page, Long userId);
    
    /**
     * 根据档案ID获取服务日志（分页）
     * @param page 分页对象
     * @param profileId 档案ID
     * @return 分页服务日志列表
     */
    IPage<ServiceLog> getServiceLogsByProfileId(Page<ServiceLog> page, Long profileId);
    
    /**
     * 根据用户ID和档案ID获取服务日志（分页）
     * @param page 分页对象
     * @param userId 用户ID
     * @param profileId 档案ID
     * @return 分页服务日志列表
     */
    IPage<ServiceLog> getServiceLogsByUserIdAndProfileId(Page<ServiceLog> page, Long userId, Long profileId);
    
    /**
     * 根据日期范围获取服务日志（分页）
     * @param page 分页对象
     * @param userId 用户ID
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return 分页服务日志列表
     */
    IPage<ServiceLog> getServiceLogsByDateRange(Page<ServiceLog> page, Long userId, LocalDate startDate, LocalDate endDate);
    
    /**
     * 创建服务日志
     * @param serviceLog 服务日志对象
     * @return 创建的服务日志
     */
    ServiceLog createServiceLog(ServiceLog serviceLog);
    
    /**
     * 更新服务日志
     * @param serviceLog 服务日志对象
     * @return 更新后的服务日志
     */
    ServiceLog updateServiceLog(ServiceLog serviceLog);
    
    /**
     * 删除服务日志
     * @param id 服务日志ID
     * @return 是否删除成功
     */
    boolean deleteServiceLog(Long id);
    
    // 兼容原有方法，用于不需要分页的场景
    List<ServiceLog> getAllServiceLogs();
    List<ServiceLog> getServiceLogsByUserId(Long userId);
    List<ServiceLog> getServiceLogsByProfileId(Long profileId);
    List<ServiceLog> getServiceLogsByUserIdAndProfileId(Long userId, Long profileId);
    List<ServiceLog> getServiceLogsByDateRange(Long userId, LocalDate startDate, LocalDate endDate);
}
