package com.example.volunteer.utils;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

/**
 * 微信工具类，用于与微信API交互
 */
@Component
public class WechatUtils {

    // 微信小程序AppID
    @Value("${wechat.appid:your-wechat-appid}")
    private String appid;

    // 微信小程序AppSecret
    @Value("${wechat.secret:your-wechat-secret}")
    private String secret;

    // 微信登录接口URL
    private static final String WX_LOGIN_URL = "https://api.weixin.qq.com/sns/jscode2session?appid=%s&secret=%s&js_code=%s&grant_type=authorization_code";

    /**
     * 根据微信小程序登录凭证code获取openid
     * @param code 微信小程序登录凭证code
     * @return 用户openid
     */
    public String getOpenid(String code) {
        try {
            // 构建请求URL
            String urlStr = String.format(WX_LOGIN_URL, appid, secret, code);
            URL url = new URL(urlStr);
            
            // 发送HTTP请求
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            connection.setConnectTimeout(5000);
            connection.setReadTimeout(5000);
            
            // 获取响应数据
            BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream()));
            StringBuilder response = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                response.append(line);
            }
            reader.close();
            
            // 解析JSON响应
            JSONObject result = JSON.parseObject(response.toString());
            
            // 检查是否包含openid字段
            if (result.containsKey("openid")) {
                return result.getString("openid");
            } else {
                // 输出错误信息
                System.err.println("微信API错误响应：" + response);
                return null;
            }
            
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}