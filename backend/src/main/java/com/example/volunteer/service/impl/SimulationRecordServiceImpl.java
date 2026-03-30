package com.example.volunteer.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.volunteer.mapper.SimulationRecordMapper;
import com.example.volunteer.model.SimulationRecord;
import com.example.volunteer.service.SimulationRecordService;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 模拟记录服务实现类
 */
@Service
public class SimulationRecordServiceImpl extends ServiceImpl<SimulationRecordMapper, SimulationRecord> implements SimulationRecordService {
    
    @Override
    public boolean saveSimulationRecord(SimulationRecord record) {
        // 设置创建时间
        record.setCreateTime(LocalDateTime.now());
        return save(record);
    }
    
    @Override
    public List<SimulationRecord> getSimulationRecordsByUserId(Long userId) {
        // 根据用户ID查询模拟记录，按创建时间倒序排列
        return baseMapper.selectList(new QueryWrapper<SimulationRecord>()
                .eq("user_id", userId)
                .orderByDesc("create_time"));
    }
    
    @Override
    public SimulationRecord getSimulationRecordByUserIdAndScenarioId(Long userId, Long scenarioId) {
        // 根据用户ID和情景ID查询模拟记录
        return baseMapper.selectOne(new QueryWrapper<SimulationRecord>()
                .eq("user_id", userId)
                .eq("scenario_id", scenarioId));
    }
}
