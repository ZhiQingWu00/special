package com.example.volunteer.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.volunteer.model.Feedback;
import java.util.Map;

/**
 * 效果反馈Service接口
 */
public interface FeedbackService extends IService<Feedback> {

    /**
     * 创建效果反馈
     * @param feedback 效果反馈对象
     * @return 创建的效果反馈
     */
    Feedback createFeedback(Feedback feedback);

    /**
     * 获取信息的反馈统计
     * @param informationId 信息ID
     * @return 反馈统计结果，包含总反馈数、有用数、无用数
     */
    Map<String, Object> getFeedbackStats(Long informationId);

    /**
     * 检查用户是否已经反馈过
     * @param userId 用户ID
     * @param informationId 信息ID
     * @return 是否已反馈
     */
    boolean checkUserFeedback(Long userId, Long informationId);
}
