package com.example.volunteer.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 档案表模型
 */
@Data
@TableName("profile")
public class Profile implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 档案ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 孩子姓名
     */
    private String childName;

    /**
     * 孩子年龄
     */
    private Integer age;

    /**
     * 性别
     */
    private String gender;

    /**
     * 出生日期
     */
    private String birthDate;

    /**
     * 联系方式
     */
    private String contactPhone;

    /**
     * 障碍类型（JSON数组）
     */
    private String disabilityType;

    /**
     * 偏好
     */
    private String preferences;

    /**
     * 敏感点
     */
    private String sensitivePoints;

    /**
     * 沟通方式
     */
    private String communicationMethods;

    /**
     * 其他信息（主要症状、首次服务内容等）
     */
    private String otherInfo;

    /**
     * 服务状态
     */
    private String serviceStatus;

    /**
     * 首次服务日期
     */
    private String firstServiceDate;

    /**
     * 备注
     */
    private String remark;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;

}
