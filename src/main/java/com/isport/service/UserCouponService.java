package com.isport.service;

import com.isport.model.entity.UserCoupon;
import com.isport.model.request.CouponPurchaseRequest;
import com.isport.model.response.UserCouponResponse;
import java.util.List;

public interface UserCouponService {
    List<UserCouponResponse> getUserCoupons(String openid);
    List<UserCouponResponse> getUserCouponsByStatus(String openid, String status);
    UserCouponResponse purchaseCoupon(String openid, CouponPurchaseRequest request);
    boolean useCoupon(Integer couponId, String openid, java.math.BigDecimal amount, Integer times);
    void expireCoupons();
    UserCouponResponse getCouponById(Integer id);
}