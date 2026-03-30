package com.example.volunteer.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.volunteer.model.Feedback;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.Map;

/**
 * 效果反馈Mapper接口
 */
@Mapper
public interface FeedbackMapper extends BaseMapper<Feedback> {

    /**
     * 获取信息的反馈统计
     * @param informationId 信息ID
     * @return 反馈统计结果，包含总反馈数、有用数、无用数
     */
    @Select("SELECT COUNT(*) as total, " +
            "SUM(CASE WHEN feedback_type = 1 THEN 1 ELSE 0 END) as usefulCount, " +
            "SUM(CASE WHEN feedback_type = 2 THEN 1 ELSE 0 END) as uselessCount " +
            "FROM feedback " +
            "WHERE information_id = #{informationId} AND deleted = 0")
    Map<String, Object> getFeedbackStats(Long informationId);

    /**
     * 检查用户是否已经反馈过
     * @param userId 用户ID
     * @param informationId 信息ID
     * @return 是否已反馈
     */
    @Select("SELECT COUNT(*) > 0 as hasFeedback " +
            "FROM feedback " +
            "WHERE user_id = #{userId} AND information_id = #{informationId} AND deleted = 0")
    boolean checkUserFeedback(Long userId, Long informationId);
}
