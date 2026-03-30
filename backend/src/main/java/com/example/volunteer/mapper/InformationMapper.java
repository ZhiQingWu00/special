package com.example.volunteer.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.volunteer.model.Information;
import org.apache.ibatis.annotations.Mapper;

/**
 * 信息库数据访问接口
 */
@Mapper
public interface InformationMapper extends BaseMapper<Information> {
}
