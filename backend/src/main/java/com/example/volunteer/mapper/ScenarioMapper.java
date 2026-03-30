package com.example.volunteer.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.volunteer.model.Scenario;
import org.apache.ibatis.annotations.Mapper;

/**
 * 情景模拟Mapper接口
 */
@Mapper
public interface ScenarioMapper extends BaseMapper<Scenario> {
    
}
