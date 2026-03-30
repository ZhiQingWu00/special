package com.example.volunteer.controller;

import com.example.volunteer.model.Information;
import com.example.volunteer.service.InformationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 信息库控制器，处理信息库相关的API请求
 */
@RestController
@RequestMapping("/api/admin/library")
public class InformationController {

    private final InformationService informationService;

    @Autowired
    public InformationController(InformationService informationService) {
        this.informationService = informationService;
    }

    /**
     * 获取所有分类
     * @return 分类列表
     */
    @GetMapping("/categories")
    public ResponseEntity<List<String>> getCategories() {
        List<String> categories = informationService.getCategories();
        return ResponseEntity.ok(categories);
    }

    /**
     * 获取信息列表
     * @param category 分类（可选）
     * @param search 搜索关键词（可选）
     * @return 信息列表
     */
    @GetMapping
    public ResponseEntity<List<Information>> getInformationList(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String search) {
        List<Information> informationList;
        if (category != null && !category.isEmpty() && search != null && !search.isEmpty()) {
            informationList = informationService.searchInformation(category, search);
        } else if (category != null && !category.isEmpty()) {
            informationList = informationService.getInformationByCategory(category);
        } else if (search != null && !search.isEmpty()) {
            informationList = informationService.searchInformation(null, search);
        } else {
            informationList = informationService.list();
        }
        return ResponseEntity.ok(informationList);
    }

    /**
     * 获取信息详情
     * @param id 信息ID
     * @return 信息详情
     */
    @GetMapping("/{id}")
    public ResponseEntity<Information> getInformationById(@PathVariable Long id) {
        Information information = informationService.getInformationById(id);
        if (information == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(information);
    }

    /**
     * 创建信息
     * @param information 信息对象
     * @return 创建的信息
     */
    @PostMapping
    public ResponseEntity<Information> createInformation(@RequestBody Information information) {
        Information createdInformation = informationService.createInformation(information);
        return ResponseEntity.ok(createdInformation);
    }

    /**
     * 更新信息
     * @param id 信息ID
     * @param information 信息对象
     * @return 更新后的信息
     */
    @PutMapping("/{id}")
    public ResponseEntity<Information> updateInformation(@PathVariable Long id, @RequestBody Information information) {
        // 检查信息是否存在
        Information existingInformation = informationService.getInformationById(id);
        if (existingInformation == null) {
            return ResponseEntity.notFound().build();
        }
        // 设置ID，确保更新的是指定的信息
        information.setId(id);
        Information updatedInformation = informationService.updateInformation(information);
        return ResponseEntity.ok(updatedInformation);
    }

    /**
     * 删除信息
     * @param id 信息ID
     * @return 删除结果
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteInformation(@PathVariable Long id) {
        // 检查信息是否存在
        Information existingInformation = informationService.getInformationById(id);
        if (existingInformation == null) {
            return ResponseEntity.notFound().build();
        }
        boolean deleted = informationService.deleteInformation(id);
        if (deleted) {
            return ResponseEntity.ok().build();
        } else {
            return ResponseEntity.internalServerError().build();
        }
    }
    
    /**
     * 获取推荐信息
     * @param disabilityType 障碍类型
     * @return 推荐信息列表
     */
    @GetMapping("/recommend")
    public ResponseEntity<List<Information>> getRecommendedInformation(@RequestParam String disabilityType) {
        List<Information> recommendedList = informationService.recommendInformation(disabilityType);
        return ResponseEntity.ok(recommendedList);
    }
}
