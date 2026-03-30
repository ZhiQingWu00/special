package com.example.volunteer.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 模拟记录VO类
 */
@Data
public class SimulationRecordVO {

    /**
     * 记录ID
     */
    private Long id;

    /**
     * 情景ID
     */
    private Long scenarioId;

    /**
     * 情景名称
     */
    private String scenarioName;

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
