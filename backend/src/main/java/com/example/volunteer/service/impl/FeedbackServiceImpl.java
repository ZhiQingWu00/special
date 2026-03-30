package com.example.volunteer.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.volunteer.mapper.FeedbackMapper;
import com.example.volunteer.model.Feedback;
import com.example.volunteer.service.FeedbackService;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.Map;

/**
 * 效果反馈Service实现类
 */
@Service
public class FeedbackServiceImpl extends ServiceImpl<FeedbackMapper, Feedback> implements FeedbackService {

    @Override
    public Feedback createFeedback(Feedback feedback) {
        // 设置创建时间和更新时间
        LocalDateTime now = LocalDateTime.now();
        feedback.setCreateTime(now);
        feedback.setUpdateTime(now);
        feedback.setDeleted(0);
        // 保存反馈
        save(feedback);
        return feedback;
    }

    @Override
    public Map<String, Object> getFeedbackStats(Long informationId) {
        // 获取反馈统计
        return baseMapper.getFeedbackStats(informationId);
    }

    @Override
    public boolean checkUserFeedback(Long userId, Long informationId) {
        // 检查用户是否已经反馈过
        return baseMapper.checkUserFeedback(userId, informationId);
    }
}
