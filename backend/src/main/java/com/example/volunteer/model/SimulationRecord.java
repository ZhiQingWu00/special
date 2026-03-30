package com.example.volunteer.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 模拟记录表模型
 */
@Data
@TableName("simulation_record")
public class SimulationRecord implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 记录ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 情景ID
     */
    private Long scenarioId;

    /**
     * 选择的选项索引
     */
    private Integer selectedOption;

    /**
     * 是否正确
     */
    private Boolean isCorrect;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

}