package com.isport.controller;

import com.isport.common.Response;
import com.isport.model.User;
import com.isport.model.WechatLoginRequest;
import com.isport.service.WechatLoginService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;

@RestController
@RequestMapping("/api/wechat")
@Validated
public class WechatLoginController {

    private static final Logger logger = LoggerFactory.getLogger(WechatLoginController.class);

    @Autowired
    private WechatLoginService wechatLoginService;

    /**
     * 微信登录
     * 接收微信小程序code，调用微信API获取openid，生成登录token
     */
    @PostMapping("/login")
    public Response<?> login(@Valid @RequestBody WechatLoginRequest request) {
        try {
            logger.info("微信登录请求");
            var result = wechatLoginService.login(request);
            return Response.success(result);
        } catch (Exception e) {
            logger.error("微信登录失败: {}", e.getMessage(), e);
            return Response.fail(500, "登录失败: " + e.getMessage());
        }
    }

    /**
     * 获取当前登录用户信息
     * 需要登录态校验，通过Authorization header传递token
     */
    @GetMapping("/user")
    public Response<?> getUserInfo(@RequestHeader @NotBlank(message = "Authorization token不能为空") String authorization) {
        try {
            // 从Authorization header中提取token
            String token = authorization.replace("Bearer ", "");
            logger.info("获取用户信息请求");
            User user = wechatLoginService.getUserByToken(token);
            if (user == null) {
                return Response.fail(401, "登录已过期，请重新登录");
            }
            return Response.success(user);
        } catch (Exception e) {
            logger.error("获取用户信息失败: {}", e.getMessage(), e);
            return Response.fail(500, "获取用户信息失败: " + e.getMessage());
        }
    }

    /**
     * 登出
     * 清除登录态，通过Authorization header传递token
     */
    @PostMapping("/logout")
    public Response<?> logout(@RequestHeader @NotBlank(message = "Authorization token不能为空") String authorization) {
        try {
            // 从Authorization header中提取token
            String token = authorization.replace("Bearer ", "");
            logger.info("登出请求");
            wechatLoginService.logout(token);
            return Response.success("登出成功");
        } catch (Exception e) {
            logger.error("登出失败: {}", e.getMessage(), e);
            return Response.fail(500, "登出失败: " + e.getMessage());
        }
    }
}
