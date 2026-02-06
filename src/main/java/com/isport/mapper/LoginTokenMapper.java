package com.isport.mapper;

import com.isport.model.entity.LoginToken;
import java.time.LocalDateTime;

public interface LoginTokenMapper {
    LoginToken selectByToken(String token);
    LoginToken selectByOpenid(String openid);
    int insert(LoginToken loginToken);
    int deleteByOpenid(String openid);
    int deleteByExpireTime(LocalDateTime expireTime);
}
