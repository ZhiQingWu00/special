package com.example.volunteer.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.volunteer.mapper.InformationMapper;
import com.example.volunteer.model.Information;
import com.example.volunteer.service.InformationService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 信息库服务实现类
 */
@Service
public class InformationServiceImpl extends ServiceImpl<InformationMapper, Information> implements InformationService {

    /**
     * 获取所有分类
     * @return 分类列表
     */
    @Override
    public List<String> getCategories() {
        List<Information> informationList = this.list();
        return informationList.stream()
                .map(Information::getCategory)
                .distinct()
                .collect(Collectors.toList());
    }

    /**
     * 根据分类获取信息列表
     * @param category 分类名称
     * @return 信息列表
     */
    @Override
    public List<Information> getInformationByCategory(String category) {
        return this.lambdaQuery()
                .eq(Information::getCategory, category)
                .list();
    }

    /**
     * 根据ID获取信息详情
     * @param id 信息ID
     * @return 信息详情
     */
    @Override
    public Information getInformationById(Long id) {
        return this.getById(id);
    }

    /**
     * 创建信息
     * @param information 信息对象
     * @return 创建的信息对象
     */
    @Override
    public Information createInformation(Information information) {
        // 设置创建时间和更新时间
        information.setCreateTime(LocalDateTime.now());
        information.setUpdateTime(LocalDateTime.now());
        // 初始化浏览量和点赞数
        information.setViewCount(0);
        information.setLikeCount(0);
        this.save(information);
        return information;
    }

    /**
     * 更新信息
     * @param information 信息对象
     * @return 更新后的信息对象
     */
    @Override
    public Information updateInformation(Information information) {
        // 设置更新时间
        information.setUpdateTime(LocalDateTime.now());
        this.updateById(information);
        return information;
    }

    /**
     * 删除信息
     * @param id 信息ID
     * @return 是否删除成功
     */
    @Override
    public boolean deleteInformation(Long id) {
        return this.removeById(id);
    }

    /**
     * 搜索信息
     * @param category 分类（可选）
     * @param keyword 搜索关键词
     * @return 信息列表
     */
    @Override
    public List<Information> searchInformation(String category, String keyword) {
        LambdaQueryWrapper<Information> queryWrapper = new LambdaQueryWrapper<>();
        
        if (category != null && !category.isEmpty()) {
            queryWrapper.eq(Information::getCategory, category);
        }
        
        if (keyword != null && !keyword.isEmpty()) {
            queryWrapper.like(Information::getTitle, keyword)
                    .or()
                    .like(Information::getContent, keyword);
        }
        
        return this.list(queryWrapper);
    }

    /**
     * 根据障碍类型推荐信息
     * @param disabilityType 障碍类型
     * @return 推荐信息列表
     */
    @Override
    public List<Information> recommendInformation(String disabilityType) {
        // 直接在数据库查询中过滤和排序，提高性能
        // 使用like查询匹配JSON数组中的障碍类型
        return this.lambdaQuery()
                .like(Information::getDisabilityTypes, disabilityType)
                .orderByDesc(Information::getViewCount)
                .orderByDesc(Information::getLikeCount)
                .last("LIMIT 10") // 限制返回10条结果
                .list();
    }
}
