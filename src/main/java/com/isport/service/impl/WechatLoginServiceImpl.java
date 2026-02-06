package com.isport.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.isport.mapper.LoginTokenMapper;
import com.isport.mapper.UserMapper;
import com.isport.model.LoginResponse;
import com.isport.model.LoginToken;
import com.isport.model.User;
import com.isport.model.WechatLoginRequest;
import com.isport.service.WechatLoginService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Service
public class WechatLoginServiceImpl implements WechatLoginService {

    private static final Logger logger = LoggerFactory.getLogger(WechatLoginServiceImpl.class);

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private LoginTokenMapper loginTokenMapper;

    @Autowired
    private RestTemplate restTemplate;

    @Autowired
    private ObjectMapper objectMapper;

    // 微信小程序AppID
    @Value("${wechat.appid:your-appid}")
    private String appId;

    // 微信小程序AppSecret
    @Value("${wechat.appsecret:your-appsecret}")
    private String appSecret;

    // 登录token过期时间（小时）
    @Value("${wechat.token.expire:24}")
    private int tokenExpireHours;

    // 是否启用mock模式（开发环境使用）
    @Value("${wechat.login.mock:false}")
    private boolean mockLogin;

    // 测试用户ID（mock模式下使用）
    @Value("${wechat.login.mock.userId:1}")
    private Integer mockUserId;

    // 微信登录API地址
    private static final String WECHAT_LOGIN_URL = "https://api.weixin.qq.com/sns/jscode2session?appid=%s&secret=%s&js_code=%s&grant_type=authorization_code";

    @Override
    @Transactional
    public LoginResponse login(WechatLoginRequest request) {
        try {
            User user;
            
            // 检查是否启用mock模式
            if (mockLogin) {
                logger.info("使用mock模式登录，测试用户ID: {}", mockUserId);
                // 直接根据测试用户ID查询用户
                user = userMapper.selectByOpenid("mock_openid_" + mockUserId);
                if (user == null) {
                    // 如果测试用户不存在，创建一个新的测试用户
                    user = new User();
                    user.setOpenid("mock_openid_" + mockUserId);
                    user.setUnionid("mock_unionid_" + mockUserId);
                    user.setNickname("测试用户" + mockUserId);
                    user.setAvatarUrl("https://example.com/avatar.jpg");
                    user.setGender(0);
                    user.setLastLoginTime(LocalDateTime.now());
                    userMapper.insert(user);
                    logger.info("创建测试用户: id={}", user.getId());
                } else {
                    // 更新最后登录时间
                    user.setLastLoginTime(LocalDateTime.now());
                    userMapper.updateLastLoginTime(user.getId(), user.getLastLoginTime());
                    logger.info("测试用户登录: id={}, nickname={}", user.getId(), user.getNickname());
                }
            } else {
                // 1. 调用微信API获取openid和session_key
                String code = request.getCode();
                String url = String.format(WECHAT_LOGIN_URL, appId, appSecret, code);
                ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.GET, null, String.class);
                Map<String, Object> wechatResponse = objectMapper.readValue(response.getBody(), Map.class);

                // 检查微信API返回是否成功
                if (wechatResponse.containsKey("errcode")) {
                    int errCode = (int) wechatResponse.get("errcode");
                    String errMsg = (String) wechatResponse.get("errmsg");
                    logger.error("微信登录失败: errcode={}, errmsg={}", errCode, errMsg);
                    throw new RuntimeException("微信登录失败: " + errMsg);
                }

                // 2. 获取openid和unionid
                String openid = (String) wechatResponse.get("openid");
                String unionid = (String) wechatResponse.get("unionid");

                // 3. 查询用户是否存在
                user = userMapper.selectByOpenid(openid);
                if (user == null) {
                    // 4. 如果用户不存在，创建新用户
                    user = new User();
                    user.setOpenid(openid);
                    user.setUnionid(unionid);
                    user.setLastLoginTime(LocalDateTime.now());
                    userMapper.insert(user);
                    logger.info("创建新用户: openid={}", openid);
                } else {
                    // 5. 如果用户存在，更新最后登录时间
                    user.setLastLoginTime(LocalDateTime.now());
                    userMapper.updateLastLoginTime(user.getId(), user.getLastLoginTime());
                    logger.info("用户登录: openid={}, nickname={}", openid, user.getNickname());
                }
            }

            // 6. 生成登录token
            String token = generateToken(user.getOpenid());
            LocalDateTime expireTime = LocalDateTime.now().plusHours(tokenExpireHours);

            // 7. 删除用户旧的token
            loginTokenMapper.deleteByOpenid(user.getOpenid());

            // 8. 保存新的token
            LoginToken loginToken = new LoginToken();
            loginToken.setOpenid(user.getOpenid());
            loginToken.setToken(token);
            loginToken.setExpireTime(expireTime);
            loginTokenMapper.insert(loginToken);

            // 9. 构建登录响应
            LoginResponse loginResponse = new LoginResponse();
            loginResponse.setToken(token);
            loginResponse.setUser(user);
            loginResponse.setExpireTime(expireTime.toEpochSecond(java.time.ZoneOffset.of("+8")) * 1000);

            return loginResponse;
        } catch (Exception e) {
            logger.error("登录失败: {}", e.getMessage(), e);
            throw new RuntimeException("登录失败: " + e.getMessage());
        }
    }

    @Override
    public User getUserByToken(String token) {
        // 1. 根据token查询登录凭证
        LoginToken loginToken = loginTokenMapper.selectByToken(token);
        if (loginToken == null) {
            return null;
        }

        // 2. 检查token是否过期
        if (loginToken.getExpireTime().isBefore(LocalDateTime.now())) {
            return null;
        }

        // 3. 查询用户信息
        return userMapper.selectByOpenid(loginToken.getOpenid());
    }

    @Override
    public boolean validateToken(String token) {
        User user = getUserByToken(token);
        return user != null;
    }

    @Override
    public void logout(String token) {
        // 1. 根据token查询登录凭证
        LoginToken loginToken = loginTokenMapper.selectByToken(token);
        if (loginToken != null) {
            // 2. 删除token
            loginTokenMapper.deleteByOpenid(loginToken.getOpenid());
            logger.info("用户登出: openid={}", loginToken.getOpenid());
        }
    }

    /**
     * 生成登录token
     */
    private String generateToken(String openid) {
        try {
            String uuid = UUID.randomUUID().toString();
            String timestamp = String.valueOf(System.currentTimeMillis());
            String data = openid + uuid + timestamp;
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(data.getBytes());
            StringBuilder sb = new StringBuilder();
            for (byte b : hash) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            logger.error("生成token失败: {}", e.getMessage(), e);
            return UUID.randomUUID().toString();
        }
    }
}
