package com.example.volunteer.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.volunteer.model.UserRole;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 用户角色关联表Mapper接口
 */
@Mapper
public interface UserRoleMapper extends BaseMapper<UserRole> {
    
    /**
     * 根据用户ID获取角色名称列表
     * @param userId 用户ID
     * @return 角色名称列表
     */
    @Select("SELECT r.code FROM role r INNER JOIN user_role ur ON r.id = ur.role_id WHERE ur.user_id = #{userId}")
    List<String> getRolesByUserId(Long userId);
    
    /**
     * 根据用户ID获取角色ID列表
     * @param userId 用户ID
     * @return 角色ID列表
     */
    @Select("SELECT role_id FROM user_role WHERE user_id = #{userId}")
    List<Long> getRoleIdsByUserId(Long userId);
}
