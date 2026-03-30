package com.example.volunteer.vo;

import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * 成长轨迹VO类
 */
@Data
public class GrowthTrackVO {

    /**
     * 总服务次数
     */
    private Long totalServiceLogs;

    /**
     * 总服务时长（小时）
     */
    private Double totalServiceHours;

    /**
     * 平均服务时长（小时）
     */
    private Double avgServiceHours;

    /**
     * 按天统计的服务数据
     */
    private Map<String, Map<String, Object>> dailyStats;

    /**
     * 最近的服务记录
     */
    private List<ServiceLogVO> recentServiceLogs;
}
