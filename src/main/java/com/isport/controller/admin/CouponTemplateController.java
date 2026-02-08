package com.isport.controller.admin;

import com.isport.common.Response;
import com.isport.model.request.CouponTemplateRequest;
import com.isport.service.CouponTemplateService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/coupons/templates")
@Validated
public class CouponTemplateController {

    private static final Logger logger = LoggerFactory.getLogger(CouponTemplateController.class);

    @Autowired
    private CouponTemplateService couponTemplateService;

    /**
     * 获取所有卡券模板
     */
    @GetMapping("/list")
    public Response<?> getAllTemplates() {
        try {
            logger.info("获取所有卡券模板");
            var result = couponTemplateService.getAllTemplates();
            return Response.success(result);
        } catch (Exception e) {
            logger.error("获取所有卡券模板失败: {}", e.getMessage(), e);
            return Response.fail(500, "获取所有卡券模板失败: " + e.getMessage());
        }
    }

    /**
     * 获取可用卡券模板
     */
    @GetMapping("/active")
    public Response<?> getActiveTemplates() {
        try {
            logger.info("获取可用卡券模板");
            var result = couponTemplateService.getActiveTemplates();
            return Response.success(result);
        } catch (Exception e) {
            logger.error("获取可用卡券模板失败: {}", e.getMessage(), e);
            return Response.fail(500, "获取可用卡券模板失败: " + e.getMessage());
        }
    }

    /**
     * 获取卡券模板详情
     */
    @GetMapping("/detail/{id}")
    public Response<?> getTemplateById(@PathVariable Integer id) {
        try {
            logger.info("获取卡券模板详情，ID: {}", id);
            var result = couponTemplateService.getTemplateById(id);
            return Response.success(result);
        } catch (IllegalArgumentException e) {
            logger.warn("获取卡券模板详情失败: {}", e.getMessage());
            return Response.fail(400, e.getMessage());
        } catch (Exception e) {
            logger.error("获取卡券模板详情失败: {}", e.getMessage(), e);
            return Response.fail(500, "获取卡券模板详情失败: " + e.getMessage());
        }
    }

    /**
     * 创建卡券模板
     */
    @PostMapping("/create")
    public Response<?> createTemplate(@Valid @RequestBody CouponTemplateRequest request) {
        try {
            logger.info("创建卡券模板: {}", request.getName());
            var result = couponTemplateService.createTemplate(request);
            return Response.success(result);
        } catch (Exception e) {
            logger.error("创建卡券模板失败: {}", e.getMessage(), e);
            return Response.fail(500, "创建卡券模板失败: " + e.getMessage());
        }
    }

    /**
     * 更新卡券模板
     */
    @PostMapping("/update")
    public Response<?> updateTemplate(@Valid @RequestBody CouponTemplateRequest request) {
        try {
            logger.info("更新卡券模板: {}", request.getName());
            var result = couponTemplateService.updateTemplate(request);
            return Response.success(result);
        } catch (IllegalArgumentException e) {
            logger.warn("更新卡券模板失败: {}", e.getMessage());
            return Response.fail(400, e.getMessage());
        } catch (Exception e) {
            logger.error("更新卡券模板失败: {}", e.getMessage(), e);
            return Response.fail(500, "更新卡券模板失败: " + e.getMessage());
        }
    }

    /**
     * 删除卡券模板
     */
    @PostMapping("/delete/{id}")
    public Response<?> deleteTemplate(@PathVariable Integer id) {
        try {
            logger.info("删除卡券模板，ID: {}", id);
            boolean result = couponTemplateService.deleteTemplate(id);
            if (result) {
                return Response.success("删除卡券模板成功");
            } else {
                return Response.fail(400, "删除卡券模板失败");
            }
        } catch (IllegalArgumentException e) {
            logger.warn("删除卡券模板失败: {}", e.getMessage());
            return Response.fail(400, e.getMessage());
        } catch (Exception e) {
            logger.error("删除卡券模板失败: {}", e.getMessage(), e);
            return Response.fail(500, "删除卡券模板失败: " + e.getMessage());
        }
    }
}