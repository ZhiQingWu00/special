package com.example.volunteer.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.volunteer.model.Profile;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 档案表Mapper接口
 */
@Mapper
public interface ProfileMapper extends BaseMapper<Profile> {
    
    /**
     * 根据用户ID获取档案列表
     * @param userId 用户ID
     * @return 档案列表
     */
    @Select("SELECT * FROM profile WHERE user_id = #{userId}")
    List<Profile> getByUserId(Long userId);
}
