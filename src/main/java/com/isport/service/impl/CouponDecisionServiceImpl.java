package com.isport.service.impl;

import com.isport.mapper.CouponTemplateMapper;
import com.isport.mapper.UserCouponMapper;
import com.isport.model.entity.CouponTemplate;
import com.isport.model.entity.UserCoupon;
import com.isport.service.CouponDecisionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class CouponDecisionServiceImpl implements CouponDecisionService {

    private static final Logger logger = LoggerFactory.getLogger(CouponDecisionServiceImpl.class);

    @Autowired
    private UserCouponMapper userCouponMapper;

    @Autowired
    private CouponTemplateMapper couponTemplateMapper;

    @Override
    public UserCoupon decideCoupon(String openid) {
        try {
            // 查询用户的所有可用卡券
            List<UserCoupon> availableCoupons = userCouponMapper.selectByOpenidAndStatus(openid, "UNUSED");
            
            if (availableCoupons.isEmpty()) {
                logger.info("用户没有可用卡券: openid={}", openid);
                return null;
            }

            // 过滤掉已过期的卡券
            LocalDateTime now = LocalDateTime.now();
            List<UserCoupon> validCoupons = availableCoupons.stream()
                    .filter(coupon -> coupon.getEndTime() == null || coupon.getEndTime().isAfter(now))
                    .toList();

            if (validCoupons.isEmpty()) {
                logger.info("用户没有有效卡券: openid={}", openid);
                return null;
            }

            // 按照优先级排序卡券
            List<UserCoupon> sortedCoupons = validCoupons.stream()
                    .sorted(new CouponComparator())
                    .toList();

            // 返回最优卡券
            UserCoupon bestCoupon = sortedCoupons.get(0);
            logger.info("为用户决策出最优卡券: openid={}, 卡券ID={}", openid, bestCoupon.getId());
            return bestCoupon;
        } catch (Exception e) {
            logger.error("卡券决策失败: {}", e.getMessage(), e);
            throw new RuntimeException("卡券决策失败", e);
        }
    }

    /**
     * 卡券比较器，按照优先级排序
     * 1. 期限卡 > 次卡 > 储值卡
     * 2. 相同类型下，优先返回将要过期的卡券
     * 3. 相同类型和过期时间下，优先选择余额/次数较多的卡券
     */
    private class CouponComparator implements Comparator<UserCoupon> {
        @Override
        public int compare(UserCoupon c1, UserCoupon c2) {
            // 类型优先级比较
            int typeCompare = compareCouponType(c1.getType(), c2.getType());
            if (typeCompare != 0) {
                return typeCompare;
            }

            // 过期时间比较（相同类型下，优先选择将要过期的卡券）
            int expireCompare = compareExpireTime(c1, c2);
            if (expireCompare != 0) {
                return expireCompare;
            }

            // 余额/次数比较（相同类型和过期时间下，优先选择余额/次数较多的卡券）
            return compareBalanceOrTimes(c1, c2, c1.getType());
        }

        /**
         * 比较卡券类型优先级
         * 期限卡 > 次卡 > 储值卡
         */
        private int compareCouponType(String type1, String type2) {
            int priority1 = getCouponTypePriority(type1);
            int priority2 = getCouponTypePriority(type2);
            return Integer.compare(priority2, priority1); // 优先级高的在前
        }

        /**
         * 获取卡券类型优先级
         */
        private int getCouponTypePriority(String type) {
            return switch (type) {
                case "PERIOD" -> 3;
                case "TIMES" -> 2;
                case "RECHARGE" -> 1;
                default -> 0;
            };
        }

        /**
         * 比较卡券过期时间
         * 优先选择将要过期的卡券
         */
        private int compareExpireTime(UserCoupon c1, UserCoupon c2) {
            if (c1.getEndTime() == null && c2.getEndTime() == null) {
                return 0;
            }
            if (c1.getEndTime() == null) {
                return 1; // 无过期时间的在后
            }
            if (c2.getEndTime() == null) {
                return -1; // 有过期时间的在前
            }
            return c1.getEndTime().compareTo(c2.getEndTime()); // 过期时间早的在前
        }

        /**
         * 比较卡券余额或次数
         * 优先选择余额/次数较多的卡券
         */
        private int compareBalanceOrTimes(UserCoupon c1, UserCoupon c2, String type) {
            if ("RECHARGE".equals(type)) {
                // 充值卡比较余额
                java.math.BigDecimal balance1 = c1.getBalance() != null ? c1.getBalance() : java.math.BigDecimal.ZERO;
                java.math.BigDecimal balance2 = c2.getBalance() != null ? c2.getBalance() : java.math.BigDecimal.ZERO;
                return balance2.compareTo(balance1); // 余额多的在前
            } else if ("TIMES".equals(type)) {
                // 次卡比较次数
                int times1 = c1.getRemainingTimes() != null ? c1.getRemainingTimes() : 0;
                int times2 = c2.getRemainingTimes() != null ? c2.getRemainingTimes() : 0;
                return Integer.compare(times2, times1); // 次数多的在前
            }
            return 0;
        }
    }
}