package com.isport.service;

import com.isport.model.response.LoginResponse;
import com.isport.model.entity.User;
import com.isport.model.request.WechatLoginRequest;

public interface WechatLoginService {
    LoginResponse login(WechatLoginRequest request);
    User getUserByToken(String token);
    boolean validateToken(String token);
    void logout(String token);
}
