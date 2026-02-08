package com.isport.model.entity;

import com.isport.model.BaseModel;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public class CouponBalanceLog extends BaseModel {
    private static final long serialVersionUID = 1234567890L;
    private Integer id;
    private Integer couponId;
    private String openid;
    private String type;
    private BigDecimal amount;
    private Integer times;
    private BigDecimal beforeBalance;
    private BigDecimal afterBalance;
    private Integer beforeTimes;
    private Integer afterTimes;
    private String description;
    private LocalDateTime createTime;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getCouponId() {
        return couponId;
    }

    public void setCouponId(Integer couponId) {
        this.couponId = couponId;
    }

    public String getOpenid() {
        return openid;
    }

    public void setOpenid(String openid) {
        this.openid = openid;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public Integer getTimes() {
        return times;
    }

    public void setTimes(Integer times) {
        this.times = times;
    }

    public BigDecimal getBeforeBalance() {
        return beforeBalance;
    }

    public void setBeforeBalance(BigDecimal beforeBalance) {
        this.beforeBalance = beforeBalance;
    }

    public BigDecimal getAfterBalance() {
        return afterBalance;
    }

    public void setAfterBalance(BigDecimal afterBalance) {
        this.afterBalance = afterBalance;
    }

    public Integer getBeforeTimes() {
        return beforeTimes;
    }

    public void setBeforeTimes(Integer beforeTimes) {
        this.beforeTimes = beforeTimes;
    }

    public Integer getAfterTimes() {
        return afterTimes;
    }

    public void setAfterTimes(Integer afterTimes) {
        this.afterTimes = afterTimes;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }
}