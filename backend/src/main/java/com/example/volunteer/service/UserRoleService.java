package com.example.volunteer.service;

import java.util.List;

/**
 * 用户角色服务接口
 */
public interface UserRoleService {
    
    /**
     * 为用户添加角色
     * @param userId 用户ID
     * @param roleId 角色ID
     */
    void addUserRole(Long userId, Long roleId);
    
    /**
     * 获取用户的所有角色
     * @param userId 用户ID
     * @return 角色名称列表
     */
    List<String> getRolesByUserId(Long userId);
    
    /**
     * 根据用户ID获取角色ID列表
     * @param userId 用户ID
     * @return 角色ID列表
     */
    List<Long> getRoleIdsByUserId(Long userId);
}
