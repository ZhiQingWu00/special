package com.example.volunteer.dto;

import lombok.Data;

/**
 * 认证请求DTO
 */
@Data
public class AuthRequest {
    /**
     * 微信小程序登录凭证code
     */
    private String code;
    
    /**
     * 用户名
     */
    private String username;
    
    /**
     * 密码
     */
    private String password;

    /**
     * 邀请码（后台注册使用）
     */
    private String inviteCode;
    
    /**
     * 用户信息（可选）
     */
    private UserInfo userInfo;
    
    /**
     * 用户信息内部类
     */
    @Data
    public static class UserInfo {
        /**
         * 用户昵称
         */
        private String nickName;
        
        /**
         * 用户头像URL
         */
        private String avatarUrl;
        
        /**
         * 用户性别：0-未知，1-男，2-女
         */
        private Integer gender;
        
        /**
         * 用户所在城市
         */
        private String city;
        
        /**
         * 用户所在省份
         */
        private String province;
        
        /**
         * 用户所在国家
         */
        private String country;
    }
}