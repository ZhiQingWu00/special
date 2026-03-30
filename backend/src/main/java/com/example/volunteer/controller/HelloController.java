package com.example.volunteer.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 测试控制器
 */
@RestController
public class HelloController {

    /**
     * 测试接口
     * @return 欢迎信息
     */
    @GetMapping("/hello")
    public String hello() {
        return "Hello from 特殊儿童服务志愿者小程序后端服务!";
    }
    
    /**
     * 根路径接口
     * @return 欢迎信息
     */
    @GetMapping("/")
    public String root() {
        return "特殊儿童服务志愿者小程序后端服务已启动! 请访问 /hello 或使用API接口.";
    }

}