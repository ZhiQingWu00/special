package com.example.volunteer.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.volunteer.mapper.ProfileMapper;
import com.example.volunteer.model.Profile;
import com.example.volunteer.service.ProfileService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 档案表Service实现类
 */
@Service
public class ProfileServiceImpl extends ServiceImpl<ProfileMapper, Profile> implements ProfileService {
    
    /**
     * 根据用户ID获取档案列表
     * @param userId 用户ID
     * @return 档案列表
     */
    @Override
    public List<Profile> getByUserId(Long userId) {
        return baseMapper.getByUserId(userId);
    }
    
    /**
     * 创建档案
     * @param profile 档案信息
     * @return 创建结果
     */
    @Override
    public boolean createProfile(Profile profile) {
        // 设置创建时间和更新时间
        LocalDateTime now = LocalDateTime.now();
        profile.setCreateTime(now);
        profile.setUpdateTime(now);
        
        // 将disabilityType转换为JSON格式（单值数组）
        if (profile.getDisabilityType() != null && !profile.getDisabilityType().startsWith("[")) {
            profile.setDisabilityType("[\"" + profile.getDisabilityType() + "\"]");
        }
        
        return save(profile);
    }
    
    /**
     * 更新档案
     * @param profile 档案信息
     * @return 更新结果
     */
    @Override
    public boolean updateProfile(Profile profile) {
        // 设置更新时间
        profile.setUpdateTime(LocalDateTime.now());
        
        // 将disabilityType转换为JSON格式（单值数组）
        if (profile.getDisabilityType() != null && !profile.getDisabilityType().startsWith("[")) {
            profile.setDisabilityType("[\"" + profile.getDisabilityType() + "\"]");
        }
        
        return updateById(profile);
    }
    
    /**
     * 删除档案
     * @param id 档案ID
     * @return 删除结果
     */
    @Override
    public boolean deleteProfile(Long id) {
        return removeById(id);
    }
}
