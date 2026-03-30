package com.example.volunteer.controller;

import com.example.volunteer.dto.AuthRequest;
import com.example.volunteer.dto.AuthResponse;
import com.example.volunteer.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 认证控制器，处理登录和微信授权登录请求
 */
@RestController
@RequestMapping("/api")
public class AuthController {

    private final AuthService authService;

    @Autowired
    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    /**
     * 微信小程序登录
     * @param authRequest 登录请求数据
     * @return 认证响应数据
     */
    @PostMapping("/app/auth/wechat")
    public ResponseEntity<AuthResponse> wechatLogin(@RequestBody AuthRequest authRequest) {
        AuthResponse response = authService.wechatLogin(authRequest);
        return ResponseEntity.ok(response);
    }

    /**
     * 用户名密码登录接口
     * @param authRequest 登录请求数据
     * @return 认证响应数据
     */
    @PostMapping("/auth/login")
    public ResponseEntity<AuthResponse> login(@RequestBody AuthRequest authRequest) {
        AuthResponse response = new AuthResponse();
        response.setSuccess(false);
        response.setMessage("该登录接口已下线，请使用 /api/admin/auth/login（网页）或 /api/app/auth/wechat（小程序）");
        return ResponseEntity.status(HttpStatus.GONE).body(response);
    }

    /**
     * Web后台登录接口（仅后台角色可用）
     */
    @PostMapping("/admin/auth/login")
    public ResponseEntity<AuthResponse> webLogin(@RequestBody AuthRequest authRequest) {
        AuthResponse response = authService.webLogin(authRequest.getUsername(), authRequest.getPassword());
        return ResponseEntity.ok(response);
    }

    /**
     * Web邀请码注册接口
     */
    @PostMapping("/admin/auth/register-invite")
    public ResponseEntity<AuthResponse> webRegisterInvite(@RequestBody AuthRequest authRequest) {
        AuthResponse response = authService.webRegisterWithInvite(
                authRequest.getUsername(),
                authRequest.getPassword(),
                authRequest.getInviteCode()
        );
        return ResponseEntity.ok(response);
    }

    /**
     * 旧Web登录接口（兼容提示）
     */
    @PostMapping("/auth/web-login")
    public ResponseEntity<AuthResponse> deprecatedWebLogin(@RequestBody AuthRequest authRequest) {
        AuthResponse response = new AuthResponse();
        response.setSuccess(false);
        response.setMessage("接口已迁移，请使用 /api/admin/auth/login");
        return ResponseEntity.status(HttpStatus.GONE).body(response);
    }

    /**
     * 旧Web邀请码注册接口（兼容提示）
     */
    @PostMapping("/auth/web-register-invite")
    public ResponseEntity<AuthResponse> deprecatedWebRegisterInvite(@RequestBody AuthRequest authRequest) {
        AuthResponse response = new AuthResponse();
        response.setSuccess(false);
        response.setMessage("接口已迁移，请使用 /api/admin/auth/register-invite");
        return ResponseEntity.status(HttpStatus.GONE).body(response);
    }

    /**
     * 旧小程序微信登录接口（兼容提示）
     */
    @PostMapping("/auth/wechat")
    public ResponseEntity<AuthResponse> deprecatedWechatLogin(@RequestBody AuthRequest authRequest) {
        AuthResponse response = new AuthResponse();
        response.setSuccess(false);
        response.setMessage("接口已迁移，请使用 /api/app/auth/wechat");
        return ResponseEntity.status(HttpStatus.GONE).body(response);
    }

    /**
     * 用户注册接口
     * @param authRequest 注册请求数据
     * @return 认证响应数据
     */
    @PostMapping("/auth/register")
    public ResponseEntity<AuthResponse> register(@RequestBody AuthRequest authRequest) {
        AuthResponse response = new AuthResponse();
        response.setSuccess(false);
        response.setMessage("该注册接口已下线，请使用后台管理员创建账号或邀请码注册接口");
        return ResponseEntity.status(HttpStatus.GONE).body(response);
    }
}