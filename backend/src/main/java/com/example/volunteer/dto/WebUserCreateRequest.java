package com.example.volunteer.dto;

import lombok.Data;

/**
 * 后台创建账号请求DTO
 */
@Data
public class WebUserCreateRequest {
    private String username;
    private String password;
    private String name;
    private String roleCode;
}
