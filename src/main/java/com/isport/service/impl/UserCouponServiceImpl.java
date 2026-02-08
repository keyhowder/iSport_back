package com.isport.service.impl;

import com.isport.mapper.CouponBalanceLogMapper;
import com.isport.mapper.CouponTemplateMapper;
import com.isport.mapper.UserCouponMapper;
import com.isport.model.entity.CouponBalanceLog;
import com.isport.model.entity.CouponTemplate;
import com.isport.model.entity.UserCoupon;
import com.isport.model.request.CouponPurchaseRequest;
import com.isport.model.response.UserCouponResponse;
import com.isport.service.CouponDecisionService;
import com.isport.service.UserCouponService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;
import java.util.UUID;

@Service
public class UserCouponServiceImpl implements UserCouponService {

    private static final Logger logger = LoggerFactory.getLogger(UserCouponServiceImpl.class);

    @Autowired
    private CouponDecisionService couponDecisionService;

    @Autowired
    private UserCouponMapper userCouponMapper;

    @Autowired
    private CouponTemplateMapper couponTemplateMapper;

    @Autowired
    private CouponBalanceLogMapper couponBalanceLogMapper;

    @Override
    public List<UserCouponResponse> getUserCoupons(String openid) {
        try {
            List<UserCoupon> coupons = userCouponMapper.selectByOpenid(openid);
            return coupons.stream().map(this::convertToResponse).collect(Collectors.toList());
        } catch (Exception e) {
            logger.error("获取用户卡券失败: {}", e.getMessage(), e);
            throw new RuntimeException("获取用户卡券失败", e);
        }
    }

    @Override
    public List<UserCouponResponse> getUserCouponsByStatus(String openid, String status) {
        try {
            List<UserCoupon> coupons = userCouponMapper.selectByOpenidAndStatus(openid, status);
            return coupons.stream().map(this::convertToResponse).collect(Collectors.toList());
        } catch (Exception e) {
            logger.error("获取用户卡券失败: {}", e.getMessage(), e);
            throw new RuntimeException("获取用户卡券失败", e);
        }
    }

    @Override
    public UserCouponResponse purchaseCoupon(String openid, CouponPurchaseRequest request) {
        try {
            // 获取卡券模板
            CouponTemplate template = couponTemplateMapper.selectById(request.getTemplateId());
            if (template == null) {
                throw new IllegalArgumentException("卡券模板不存在");
            }
            if (!"ACTIVE".equals(template.getStatus())) {
                throw new IllegalArgumentException("卡券模板不可用");
            }

            // 创建用户卡券
            UserCoupon userCoupon = new UserCoupon();
            userCoupon.setTemplateId(template.getId());
            userCoupon.setOpenid(openid);
            userCoupon.setCouponNo(generateCouponNo());
            userCoupon.setType(template.getType()); // 设置卡券类型
            userCoupon.setStatus("UNUSED");

            // 根据卡券类型设置有效期、使用次数和余额
            LocalDateTime now = LocalDateTime.now();
            if ("PERIOD".equals(template.getType())) {
                // 期限卡
                userCoupon.setStartTime(now);
                userCoupon.setEndTime(now.plusDays(template.getPeriodDays()));
                userCoupon.setBalance(BigDecimal.ZERO);
            } else if ("TIMES".equals(template.getType())) {
                // 次卡
                userCoupon.setStartTime(now);
                userCoupon.setEndTime(now.plusYears(1)); // 次卡默认有效期1年
                userCoupon.setRemainingTimes(template.getTimes());
                userCoupon.setBalance(BigDecimal.ZERO);
            } else if ("RECHARGE".equals(template.getType())) {
                // 充值卡
                userCoupon.setStartTime(now);
                userCoupon.setEndTime(now.plusYears(1)); // 充值卡默认有效期1年
                userCoupon.setBalance(template.getFaceValue()); // 设置充值卡余额为面值
            }

            userCouponMapper.insert(userCoupon);
            logger.info("用户购买卡券成功: openid={}, 卡券={}", openid, template.getName());
            return convertToResponse(userCoupon);
        } catch (IllegalArgumentException e) {
            logger.warn("购买卡券失败: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("购买卡券失败: {}", e.getMessage(), e);
            throw new RuntimeException("购买卡券失败", e);
        }
    }

    @Override
    public boolean useCoupon(Integer couponId, String openid, BigDecimal amount, Integer times) {
        try {
            // 获取用户卡券
            UserCoupon userCoupon = couponDecisionService.decideCoupon(openid);
            if (userCoupon == null) {
                throw new IllegalArgumentException("卡券不存在");
            }
            if (!openid.equals(userCoupon.getOpenid())) {
                throw new IllegalArgumentException("卡券不属于当前用户");
            }
            if (!"UNUSED".equals(userCoupon.getStatus())) {
                throw new IllegalArgumentException("卡券不可用");
            }
            if (userCoupon.getEndTime() != null && userCoupon.getEndTime().isBefore(LocalDateTime.now())) {
                throw new IllegalArgumentException("卡券已过期");
            }

            // 获取卡券模板
            CouponTemplate template = couponTemplateMapper.selectById(userCoupon.getTemplateId());
            if (template == null) {
                throw new IllegalArgumentException("卡券模板不存在");
            }

            // 创建余额变动记录
            CouponBalanceLog log = new CouponBalanceLog();
            log.setCouponId(couponId);
            log.setOpenid(openid);
            log.setType(template.getType());
            log.setBeforeBalance(userCoupon.getBalance() != null ? userCoupon.getBalance() : BigDecimal.ZERO);
            log.setBeforeTimes(userCoupon.getRemainingTimes() != null ? userCoupon.getRemainingTimes() : 0);

            // 根据卡券类型处理使用逻辑
            if ("TIMES".equals(template.getType())) {
                // 次卡：根据传入的次数扣减剩余次数
                if (times == null || times <= 0) {
                    throw new IllegalArgumentException("使用次数必须大于0");
                }
                int remainingTimes = userCoupon.getRemainingTimes();
                if (remainingTimes < times) {
                    throw new IllegalArgumentException("卡券使用次数不足");
                }
                remainingTimes -= times;
                userCoupon.setRemainingTimes(remainingTimes);
                if (remainingTimes <= 0) {
                    userCoupon.setStatus("USED");
                }
                userCouponMapper.update(userCoupon);

                // 设置余额变动记录
                log.setTimes(times);
                log.setAfterBalance(BigDecimal.ZERO);
                log.setAfterTimes(remainingTimes);
                log.setDescription("使用次卡 " + times + " 次");
            } else if ("RECHARGE".equals(template.getType())) {
                // 充值卡：根据传入的面额扣减余额
                if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
                    throw new IllegalArgumentException("使用金额必须大于0");
                }
                BigDecimal balance = userCoupon.getBalance() != null ? userCoupon.getBalance() : BigDecimal.ZERO;
                if (balance.compareTo(amount) < 0) {
                    throw new IllegalArgumentException("卡券余额不足");
                }
                balance = balance.subtract(amount);
                userCoupon.setBalance(balance);
                if (balance.compareTo(BigDecimal.ZERO) <= 0) {
                    userCoupon.setStatus("USED");
                }
                userCouponMapper.update(userCoupon);

                // 设置余额变动记录
                log.setAmount(amount);
                log.setAfterBalance(balance);
                log.setAfterTimes(-1);
                log.setDescription("使用充值卡 " + amount + " 元");
            } else {
                // 期限卡：

                // 设置余额变动记录
                log.setAfterBalance(BigDecimal.valueOf(-1));
                log.setAfterTimes(-1);
                log.setDescription("使用期限卡");
            }

            // 插入余额变动记录
            couponBalanceLogMapper.insert(log);

            logger.info("用户使用卡券成功: openid={}, 卡券ID={}", openid, couponId);
            return true;
        } catch (IllegalArgumentException e) {
            logger.warn("使用卡券失败: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("使用卡券失败: {}", e.getMessage(), e);
            throw new RuntimeException("使用卡券失败", e);
        }
    }

    @Override
    public void expireCoupons() {
        try {
            List<UserCoupon> expiredCoupons = userCouponMapper.selectExpired();
            for (UserCoupon coupon : expiredCoupons) {
                userCouponMapper.updateStatus(coupon.getId(), "EXPIRED");
            }
            if (!expiredCoupons.isEmpty()) {
                logger.info("处理过期卡券: 共{}张", expiredCoupons.size());
            }
        } catch (Exception e) {
            logger.error("处理过期卡券失败: {}", e.getMessage(), e);
            throw new RuntimeException("处理过期卡券失败", e);
        }
    }

    @Override
    public UserCouponResponse getCouponById(Integer id) {
        try {
            UserCoupon coupon = userCouponMapper.selectById(id);
            if (coupon == null) {
                throw new IllegalArgumentException("卡券不存在");
            }
            return convertToResponse(coupon);
        } catch (IllegalArgumentException e) {
            logger.warn("获取卡券失败: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("获取卡券失败: {}", e.getMessage(), e);
            throw new RuntimeException("获取卡券失败", e);
        }
    }

    private UserCouponResponse convertToResponse(UserCoupon userCoupon) {
        UserCouponResponse response = new UserCouponResponse();
        response.setId(userCoupon.getId());
        response.setTemplateId(userCoupon.getTemplateId());
        response.setOpenid(userCoupon.getOpenid());
        response.setCouponNo(userCoupon.getCouponNo());
        response.setType(userCoupon.getType()); // 设置卡券类型
        response.setStatus(userCoupon.getStatus());
        response.setStartTime(userCoupon.getStartTime());
        response.setEndTime(userCoupon.getEndTime());
        response.setRemainingTimes(userCoupon.getRemainingTimes());
        response.setBalance(userCoupon.getBalance());
        response.setCreateTime(userCoupon.getCreateTime());

        // 获取卡券模板信息
        CouponTemplate template = couponTemplateMapper.selectById(userCoupon.getTemplateId());
        if (template != null) {
            response.setTemplateName(template.getName());
            response.setTemplateType(template.getType());
            response.setTemplateDescription(template.getDescription());
        }

        return response;
    }

    private String generateCouponNo() {
        // 生成唯一的卡券编号
        return "CP" + LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyyMMddHHmmss")) + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
}