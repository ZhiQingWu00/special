package com.example.volunteer.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.volunteer.model.Information;

import java.util.List;

/**
 * 信息库服务接口
 */
public interface InformationService extends IService<Information> {
    
    /**
     * 获取所有分类
     * @return 分类列表
     */
    List<String> getCategories();
    
    /**
     * 根据分类获取信息
     * @param category 分类
     * @return 信息列表
     */
    List<Information> getInformationByCategory(String category);
    
    /**
     * 根据ID获取信息
     * @param id 信息ID
     * @return 信息对象
     */
    Information getInformationById(Long id);
    
    /**
     * 创建信息
     * @param information 信息对象
     * @return 创建的信息
     */
    Information createInformation(Information information);
    
    /**
     * 更新信息
     * @param information 信息对象
     * @return 更新后的信息
     */
    Information updateInformation(Information information);
    
    /**
     * 删除信息
     * @param id 信息ID
     * @return 是否删除成功
     */
    boolean deleteInformation(Long id);
    
    /**
     * 搜索信息
     * @param category 分类（可选）
     * @param keyword 搜索关键词
     * @return 信息列表
     */
    List<Information> searchInformation(String category, String keyword);
    
    /**
     * 根据障碍类型推荐信息
     * @param disabilityType 障碍类型
     * @return 推荐信息列表
     */
    List<Information> recommendInformation(String disabilityType);
}
