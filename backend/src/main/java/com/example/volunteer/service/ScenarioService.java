package com.example.volunteer.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.volunteer.model.Scenario;
import java.util.List;

/**
 * 情景模拟服务接口
 */
public interface ScenarioService extends IService<Scenario> {
    
    /**
     * 获取情景列表
     * @return 情景列表
     */
    List<Scenario> getScenarioList();
    
    /**
     * 根据ID获取情景详情
     * @param id 情景ID
     * @return 情景详情
     */
    Scenario getScenarioById(Long id);
    
    /**
     * 根据类型获取情景列表
     * @param type 情景类型
     * @return 情景列表
     */
    List<Scenario> getScenariosByType(String type);
}
