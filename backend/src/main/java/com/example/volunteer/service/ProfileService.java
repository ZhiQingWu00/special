package com.example.volunteer.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.volunteer.model.Profile;

import java.util.List;

/**
 * 档案表Service接口
 */
public interface ProfileService extends IService<Profile> {
    
    /**
     * 根据用户ID获取档案列表
     * @param userId 用户ID
     * @return 档案列表
     */
    List<Profile> getByUserId(Long userId);
    
    /**
     * 创建档案
     * @param profile 档案信息
     * @return 创建结果
     */
    boolean createProfile(Profile profile);
    
    /**
     * 更新档案
     * @param profile 档案信息
     * @return 更新结果
     */
    boolean updateProfile(Profile profile);
    
    /**
     * 删除档案
     * @param id 档案ID
     * @return 删除结果
     */
    boolean deleteProfile(Long id);
}
