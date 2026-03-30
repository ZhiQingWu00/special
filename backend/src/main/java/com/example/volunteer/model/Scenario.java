package com.example.volunteer.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 情景模拟表模型
 */
@Data
@TableName("scenario")
public class Scenario implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 情景ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 情景标题
     */
    private String title;

    /**
     * 情景描述
     */
    private String description;

    /**
     * 情景类型
     */
    private String type;

    /**
     * 图片URL
     */
    private String imageUrl;

    /**
     * 选项（JSON数组）
     */
    @com.baomidou.mybatisplus.annotation.TableField(typeHandler = com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler.class)
    private List<String> options;

    /**
     * 正确答案索引
     */
    private Integer correctAnswer;

    /**
     * 答案解释
     */
    private String explanation;

    /**
     * 最佳实践
     */
    private String bestPractice;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;

}