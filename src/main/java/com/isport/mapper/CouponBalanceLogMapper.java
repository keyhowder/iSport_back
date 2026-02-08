package com.isport.mapper;

import com.isport.model.entity.CouponBalanceLog;
import java.util.List;

public interface CouponBalanceLogMapper {
    int insert(CouponBalanceLog log);
    List<CouponBalanceLog> selectByCouponId(Integer couponId);
    List<CouponBalanceLog> selectByOpenid(String openid);
}