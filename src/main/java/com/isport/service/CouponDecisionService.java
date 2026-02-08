package com.isport.service;

import com.isport.model.entity.UserCoupon;

public interface CouponDecisionService {
    /**
     * 根据用户openid决策出最优的卡券
     * @param openid 用户openid
     * @return 最优卡券对象
     */
    UserCoupon decideCoupon(String openid);
}