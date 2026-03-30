package com.example.volunteer.dto;

import lombok.Data;

/**
 * 认证响应DTO
 */
@Data
public class AuthResponse {
    /**
     * 认证是否成功
     */
    private boolean success;
    
    /**
     * 错误信息（如果认证失败）
     */
    private String message;
    
    /**
     * JWT令牌
     */
    private String token;
    
    /**
     * 用户信息
     */
    private UserInfo userInfo;
    
    /**
     * 用户信息内部类
     */
    @Data
    public static class UserInfo {
        /**
         * 用户ID
         */
        private Long id;
        
        /**
         * 用户openid
         */
        private String openid;
        
        /**
         * 用户姓名
         */
        private String name;
        
        /**
         * 用户头像URL
         */
        private String avatar;
        
        /**
         * 用户性别：0-未知，1-男，2-女
         */
        private Integer gender;
        
        /**
         * 用户角色列表
         */
        private String[] roles;

        /**
         * 登录渠道：WEB/MINIAPP
         */
        private String loginChannel;
    }
}