package com.example.volunteer.vo;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 服务日志VO类
 */
@Data
public class ServiceLogVO {
    /**
     * 日志ID
     */
    private Long id;

    /**
     * 档案ID
     */
    private Long profileId;

    /**
     * 档案名称
     */
    private String profileName;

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

    /**
     * 创建时间
     */
    private LocalDateTime createTime;
}