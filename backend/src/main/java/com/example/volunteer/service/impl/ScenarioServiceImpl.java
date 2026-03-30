package com.example.volunteer.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.volunteer.mapper.ScenarioMapper;
import com.example.volunteer.model.Scenario;
import com.example.volunteer.service.ScenarioService;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 情景模拟服务实现类
 */
@Service
public class ScenarioServiceImpl extends ServiceImpl<ScenarioMapper, Scenario> implements ScenarioService {
    
    @Override
    public List<Scenario> getScenarioList() {
        // 查询所有情景，按创建时间倒序排列
        return baseMapper.selectList(new QueryWrapper<Scenario>().orderByDesc("create_time"));
    }
    
    @Override
    public Scenario getScenarioById(Long id) {
        // 根据ID查询情景
        return baseMapper.selectById(id);
    }
    
    @Override
    public List<Scenario> getScenariosByType(String type) {
        // 根据类型查询情景，按创建时间倒序排列
        return baseMapper.selectList(new QueryWrapper<Scenario>()
                .eq("type", type)
                .orderByDesc("create_time"));
    }
    
    @Override
    public boolean save(Scenario scenario) {
        try {
            // 自动填充创建时间和更新时间
            LocalDateTime now = LocalDateTime.now();
            scenario.setCreateTime(now);
            scenario.setUpdateTime(now);
            return super.save(scenario);
        } catch (Exception e) {
            e.printStackTrace();
            throw e;
        }
    }
    
    @Override
    public boolean updateById(Scenario scenario) {
        try {
            // 自动填充更新时间
            scenario.setUpdateTime(LocalDateTime.now());
            return super.updateById(scenario);
        } catch (Exception e) {
            e.printStackTrace();
            throw e;
        }
    }
}
