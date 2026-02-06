package com.isport.service;

import com.isport.model.LoginResponse;
import com.isport.model.User;
import com.isport.model.WechatLoginRequest;

public interface WechatLoginService {
    LoginResponse login(WechatLoginRequest request);
    User getUserByToken(String token);
    boolean validateToken(String token);
    void logout(String token);
}
