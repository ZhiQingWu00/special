package com.example.volunteer.service.impl;

import com.example.volunteer.model.Profile;
import com.example.volunteer.model.ServiceLog;
import com.example.volunteer.service.GrowthTrackService;
import com.example.volunteer.service.ProfileService;
import com.example.volunteer.service.ServiceLogService;
import com.example.volunteer.vo.GrowthTrackVO;
import com.example.volunteer.vo.ServiceLogVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 成长轨迹服务实现类
 */
@Service
public class GrowthTrackServiceImpl implements GrowthTrackService {

    @Autowired
    private ServiceLogService serviceLogService;

    @Autowired
    private ProfileService profileService;

    @Override
    public GrowthTrackVO getGrowthTrack(Long userId) {
        // 获取用户的所有服务日志
        List<ServiceLog> serviceLogs = serviceLogService.getServiceLogsByUserId(userId);
        GrowthTrackVO growthTrackVO = new GrowthTrackVO();

        // 计算总服务次数
        long totalServiceLogs = serviceLogs.size();

        // 计算总服务时长
        double totalServiceHours = serviceLogs.stream()
                .mapToDouble(log -> log.getServiceHours() != null ? log.getServiceHours() : 0.0)
                .sum();

        // 计算平均服务时长
        double avgServiceHours = totalServiceLogs > 0 ? totalServiceHours / totalServiceLogs : 0.0;

        // 设置基本统计信息
        growthTrackVO.setTotalServiceLogs(totalServiceLogs);
        growthTrackVO.setTotalServiceHours(totalServiceHours);
        growthTrackVO.setAvgServiceHours(avgServiceHours);

        // 设置按天统计的数据
        growthTrackVO.setDailyStats(getDailyStatsPrivate(userId));

        // 设置最近的服务记录（按创建时间倒序排序，取前10条）
        List<ServiceLogVO> recentServiceLogs = serviceLogs.stream()
                .sorted(Comparator.comparing(ServiceLog::getCreateTime).reversed())
                .limit(10)
                .map(this::convertToVO)
                .collect(Collectors.toList());
        growthTrackVO.setRecentServiceLogs(recentServiceLogs);

        return growthTrackVO;
    }

    @Override
    public Map<String, Map<String, Object>> getDailyStats(Long userId) {
        // 调用私有方法获取按天统计的服务日志数据
        return getDailyStatsPrivate(userId);
    }
    
    /**
     * 获取用户按天统计的服务日志数据
     * @param userId 用户ID
     * @return 按天统计的服务日志数据
     */
    private Map<String, Map<String, Object>> getDailyStatsPrivate(Long userId) {
        List<ServiceLog> serviceLogs = serviceLogService.getServiceLogsByUserId(userId);
        Map<String, Map<String, Object>> dailyStats = new HashMap<>();

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

        for (ServiceLog log : serviceLogs) {
            String date = log.getServiceDate().format(formatter);
            Map<String, Object> stats = dailyStats.getOrDefault(date, new HashMap<>());

            // 统计服务次数
            Long count = (Long) stats.getOrDefault("count", 0L);
            stats.put("count", count + 1);

            // 统计服务时长
            Double hours = (Double) stats.getOrDefault("hours", 0.0);
            stats.put("hours", hours + (log.getServiceHours() != null ? log.getServiceHours() : 0.0));

            dailyStats.put(date, stats);
        }

        return dailyStats;
    }

    @Override
    public Map<String, Object> getProgressStats(Long userId) {
        // 获取用户的所有服务日志
        List<ServiceLog> serviceLogs = serviceLogService.getServiceLogsByUserId(userId);
        Map<String, Object> progressStats = new HashMap<>();

        // 计算总服务次数
        long totalServiceLogs = serviceLogs.size();

        // 计算总服务时长
        double totalServiceHours = serviceLogs.stream()
                .mapToDouble(log -> log.getServiceHours() != null ? log.getServiceHours() : 0.0)
                .sum();

        // 计算平均服务时长
        double avgServiceHours = totalServiceLogs > 0 ? totalServiceHours / totalServiceLogs : 0.0;

        // 计算服务天数
        long serviceDays = serviceLogs.stream()
                .map(log -> log.getServiceDate())
                .distinct()
                .count();

        progressStats.put("totalServiceLogs", totalServiceLogs);
        progressStats.put("totalServiceHours", totalServiceHours);
        progressStats.put("avgServiceHours", avgServiceHours);
        progressStats.put("serviceDays", serviceDays);

        return progressStats;
    }



    /**
     * 将ServiceLog转换为ServiceLogVO
     * @param log ServiceLog对象
     * @return ServiceLogVO对象
     */
    private ServiceLogVO convertToVO(ServiceLog log) {
        ServiceLogVO vo = new ServiceLogVO();
        BeanUtils.copyProperties(log, vo);

        // 获取档案名称
        if (log.getProfileId() != null) {
            Profile profile = profileService.getById(log.getProfileId());
            if (profile != null) {
                vo.setProfileName(profile.getChildName());
            }
        }

        return vo;
    }
}
