package com.example.volunteer.service;

import com.example.volunteer.model.SimulationRecord;
import com.example.volunteer.vo.GrowthTrackVO;

import java.util.List;
import java.util.Map;

/**
 * 成长轨迹服务接口
 */
public interface GrowthTrackService {

    /**
     * 获取用户的成长轨迹数据
     * @param userId 用户ID
     * @return 成长轨迹数据
     */
    GrowthTrackVO getGrowthTrack(Long userId);

    /**
     * 获取用户按天的服务日志统计
     * @param userId 用户ID
     * @return 按天统计的服务日志
     */
    Map<String, Map<String, Object>> getDailyStats(Long userId);

    /**
     * 获取用户的学习进度和正确率
     * @param userId 用户ID
     * @return 学习进度和正确率
     */
    Map<String, Object> getProgressStats(Long userId);
}
