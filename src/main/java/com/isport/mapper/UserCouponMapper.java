package com.isport.mapper;

import com.isport.model.entity.UserCoupon;
import java.util.List;

public interface UserCouponMapper {
    List<UserCoupon> selectByOpenid(String openid);
    List<UserCoupon> selectByOpenidAndStatus(String openid, String status);
    UserCoupon selectById(Integer id);
    UserCoupon selectByCouponNo(String couponNo);
    int insert(UserCoupon userCoupon);
    int update(UserCoupon userCoupon);
    int updateStatus(Integer id, String status);
    int updateRemainingTimes(Integer id, Integer remainingTimes);
    int updateBalance(Integer id, java.math.BigDecimal balance);
    List<UserCoupon> selectExpired();
}