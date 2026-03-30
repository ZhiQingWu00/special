package com.example.volunteer.model;

import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 服务日志表模型
 */
@Data
@TableName("service_log")
public class ServiceLog implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 日志ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 用户ID
     */
    private Long userId;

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

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;

}