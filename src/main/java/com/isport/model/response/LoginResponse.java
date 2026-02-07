package com.isport.model.response;

import com.isport.model.BaseModel;
import com.isport.model.entity.User;

public class LoginResponse extends BaseModel {
    private static final long serialVersionUID = 789456123L;
    private String token;
    private User user;
    private long expireTime;

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public long getExpireTime() {
        return expireTime;
    }

    public void setExpireTime(long expireTime) {
        this.expireTime = expireTime;
    }
}