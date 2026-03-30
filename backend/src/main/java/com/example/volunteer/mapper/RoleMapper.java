package com.example.volunteer.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.volunteer.model.Role;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

/**
 * 角色表Mapper接口
 */
@Mapper
public interface RoleMapper extends BaseMapper<Role> {

    /**
     * 根据角色编码查询角色
     * @param code 角色编码
     * @return 角色对象
     */
    @Select("SELECT * FROM role WHERE code = #{code} LIMIT 1")
    Role getByCode(String code);

    /**
     * 根据角色名称查询角色
     * @param name 角色名称
     * @return 角色对象
     */
    @Select("SELECT * FROM role WHERE name = #{name} LIMIT 1")
    Role getByName(String name);
}
