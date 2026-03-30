package com.example.volunteer.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Web后台认证配置（建议由配置中心或环境变量提供）
 */
@Component
@ConfigurationProperties(prefix = "auth.web")
public class AuthWebProperties {

    /**
     * 邀请码列表，逗号分隔
     */
    private String inviteCodes;

    /**
     * 后台邀请码注册默认角色
     */
    private String defaultRegisterRole;

    public String getInviteCodes() {
        return inviteCodes;
    }

    public void setInviteCodes(String inviteCodes) {
        this.inviteCodes = inviteCodes;
    }

    public String getDefaultRegisterRole() {
        return defaultRegisterRole;
    }

    public void setDefaultRegisterRole(String defaultRegisterRole) {
        this.defaultRegisterRole = defaultRegisterRole;
    }
}
