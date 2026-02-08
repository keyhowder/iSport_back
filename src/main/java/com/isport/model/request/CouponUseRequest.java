package com.isport.model.request;

import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public class CouponUseRequest {
    @NotNull(message = "卡券ID不能为空")
    private Integer couponId;
    private BigDecimal amount;
    private Integer times;

    public Integer getCouponId() {
        return couponId;
    }

    public void setCouponId(Integer couponId) {
        this.couponId = couponId;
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
}