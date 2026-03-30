package com.example.volunteer.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.volunteer.model.SimulationRecord;
import java.util.List;

/**
 * 模拟记录服务接口
 */
public interface SimulationRecordService extends IService<SimulationRecord> {
    
    /**
     * 保存模拟记录
     * @param record 模拟记录
     * @return 保存结果
     */
    boolean saveSimulationRecord(SimulationRecord record);
    
    /**
     * 获取用户的模拟记录列表
     * @param userId 用户ID
     * @return 模拟记录列表
     */
    List<SimulationRecord> getSimulationRecordsByUserId(Long userId);
    
    /**
     * 获取用户在特定情景的模拟记录
     * @param userId 用户ID
     * @param scenarioId 情景ID
     * @return 模拟记录
     */
    SimulationRecord getSimulationRecordByUserIdAndScenarioId(Long userId, Long scenarioId);
}
