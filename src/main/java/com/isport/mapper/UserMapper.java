package com.isport.mapper;

import com.isport.model.entity.User;
import java.time.LocalDateTime;

public interface UserMapper {
    User selectByOpenid(String openid);
    User selectById(Integer id);
    int insert(User user);
    int update(User user);
    int updateLastLoginTime(Integer id, LocalDateTime lastLoginTime);
}
