package com.example.volunteer.dto;

import lombok.Data;

import java.time.LocalDate;

/**
 * 服务日志DTO，用于接收前端请求
 */
@Data
public class ServiceLogDTO {
    
    /**
     * 档案ID
     */
    private Long profileId;
    
    /**
     * 服务日期
     */
    private LocalDate serviceDate;
    
    /**
     * 活动内容
     */
    private String activities;
    
    /**
     * 积极行为
     */
    private String positiveBehaviors;
    
    /**
     * 挑战
     */
    private String challenges;
    
    /**
     * 反思
     */
    private String reflections;
    
    /**
     * 下一步计划
     */
    private String nextPlans;
    
    /**
     * 服务时长（小时）
     */
    private Double serviceHours;
}