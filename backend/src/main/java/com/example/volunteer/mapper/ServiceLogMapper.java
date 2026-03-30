package com.example.volunteer.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.volunteer.model.ServiceLog;
import org.apache.ibatis.annotations.Mapper;

/**
 * 服务日志Mapper接口
 */
@Mapper
public interface ServiceLogMapper extends BaseMapper<ServiceLog> {
}
