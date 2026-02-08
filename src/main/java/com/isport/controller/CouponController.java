package com.isport.controller;

import com.isport.common.RequestContext;
import com.isport.common.Response;
import com.isport.model.request.CouponPurchaseRequest;
import com.isport.model.request.CouponUseRequest;
import com.isport.service.CouponTemplateService;
import com.isport.service.UserCouponService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/coupons")
@Validated
public class CouponController {

    private static final Logger logger = LoggerFactory.getLogger(CouponController.class);

    @Autowired
    private CouponTemplateService couponTemplateService;

    @Autowired
    private UserCouponService userCouponService;

    /**
     * 获取可售卡券模板列表
     */
    @GetMapping("/templates")
    public Response<?> getAvailableTemplates() {
        try {
            logger.info("获取可售卡券模板列表");
            var result = couponTemplateService.getActiveTemplates();
            return Response.success(result);
        } catch (Exception e) {
            logger.error("获取可售卡券模板列表失败: {}", e.getMessage(), e);
            return Response.fail(500, "获取可售卡券模板列表失败: " + e.getMessage());
        }
    }

    /**
     * 购买卡券
     */
    @PostMapping("/purchase")
    public Response<?> purchaseCoupon(@Valid @RequestBody CouponPurchaseRequest request) {
        try {
            // 从请求上下文获取当前登录用户openid
            String openid = RequestContext.getOpenid();
            logger.info("用户购买卡券，openid: {}, 模板ID: {}", openid, request.getTemplateId());
            var result = userCouponService.purchaseCoupon(openid, request);
            return Response.success(result);
        } catch (IllegalArgumentException e) {
            logger.warn("购买卡券失败: {}", e.getMessage());
            return Response.fail(400, e.getMessage());
        } catch (Exception e) {
            logger.error("购买卡券失败: {}", e.getMessage(), e);
            return Response.fail(500, "购买卡券失败: " + e.getMessage());
        }
    }

    /**
     * 获取用户卡券列表
     */
    @GetMapping("/my/list")
    public Response<?> getUserCoupons() {
        try {
            // 从请求上下文获取当前登录用户openid
            String openid = RequestContext.getOpenid();
            logger.info("获取用户卡券列表，openid: {}", openid);
            var result = userCouponService.getUserCoupons(openid);
            return Response.success(result);
        } catch (Exception e) {
            logger.error("获取用户卡券列表失败: {}", e.getMessage(), e);
            return Response.fail(500, "获取用户卡券列表失败: " + e.getMessage());
        }
    }

    /**
     * 获取用户卡券列表（按状态）
     */
    @GetMapping("/my/list/{status}")
    public Response<?> getUserCouponsByStatus(@PathVariable String status) {
        try {
            // 从请求上下文获取当前登录用户openid
            String openid = RequestContext.getOpenid();
            logger.info("获取用户卡券列表，openid: {}, 状态: {}", openid, status);
            var result = userCouponService.getUserCouponsByStatus(openid, status);
            return Response.success(result);
        } catch (Exception e) {
            logger.error("获取用户卡券列表失败: {}", e.getMessage(), e);
            return Response.fail(500, "获取用户卡券列表失败: " + e.getMessage());
        }
    }

    /**
     * 获取卡券详情
     */
    @GetMapping("/my/detail/{id}")
    public Response<?> getCouponDetail(@PathVariable Integer id) {
        try {
            // 从请求上下文获取当前登录用户openid
            String openid = RequestContext.getOpenid();
            logger.info("获取卡券详情，openid: {}, 卡券ID: {}", openid, id);
            var result = userCouponService.getCouponById(id);
            // 验证卡券是否属于当前用户
            if (!openid.equals(result.getOpenid())) {
                logger.warn("卡券不属于当前用户: openid={}, 卡券ID={}", openid, id);
                return Response.fail(403, "卡券不属于当前用户");
            }
            return Response.success(result);
        } catch (IllegalArgumentException e) {
            logger.warn("获取卡券详情失败: {}", e.getMessage());
            return Response.fail(400, e.getMessage());
        } catch (Exception e) {
            logger.error("获取卡券详情失败: {}", e.getMessage(), e);
            return Response.fail(500, "获取卡券详情失败: " + e.getMessage());
        }
    }

    /**
     * 使用卡券
     */
    @PostMapping("/use")
    public Response<?> useCoupon(@Valid @RequestBody CouponUseRequest request) {
        try {
            // 从请求上下文获取当前登录用户openid
            String openid = RequestContext.getOpenid();
            Integer couponId = request.getCouponId();
            logger.info("用户使用卡券，openid: {}, 卡券ID: {}, 金额: {}, 次数: {}", 
                    openid, couponId, request.getAmount(), request.getTimes());
            boolean result = userCouponService.useCoupon(couponId, openid, request.getAmount(), request.getTimes());
            if (result) {
                return Response.success("使用卡券成功");
            } else {
                return Response.fail(400, "使用卡券失败");
            }
        } catch (IllegalArgumentException e) {
            logger.warn("使用卡券失败: {}", e.getMessage());
            return Response.fail(400, e.getMessage());
        } catch (Exception e) {
            logger.error("使用卡券失败: {}", e.getMessage(), e);
            return Response.fail(500, "使用卡券失败: " + e.getMessage());
        }
    }

}