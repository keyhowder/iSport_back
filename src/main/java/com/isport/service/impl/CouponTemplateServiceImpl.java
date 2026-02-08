package com.isport.service.impl;

import com.isport.mapper.CouponTemplateMapper;
import com.isport.model.entity.CouponTemplate;
import com.isport.model.request.CouponTemplateRequest;
import com.isport.model.response.CouponTemplateResponse;
import com.isport.service.CouponTemplateService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class CouponTemplateServiceImpl implements CouponTemplateService {

    private static final Logger logger = LoggerFactory.getLogger(CouponTemplateServiceImpl.class);

    @Autowired
    private CouponTemplateMapper couponTemplateMapper;

    @Override
    public List<CouponTemplateResponse> getAllTemplates() {
        try {
            List<CouponTemplate> templates = couponTemplateMapper.selectAll();
            return templates.stream().map(this::convertToResponse).collect(Collectors.toList());
        } catch (Exception e) {
            logger.error("获取所有卡券模板失败: {}", e.getMessage(), e);
            throw new RuntimeException("获取所有卡券模板失败", e);
        }
    }

    @Override
    public List<CouponTemplateResponse> getActiveTemplates() {
        try {
            List<CouponTemplate> templates = couponTemplateMapper.selectActive();
            return templates.stream().map(this::convertToResponse).collect(Collectors.toList());
        } catch (Exception e) {
            logger.error("获取可用卡券模板失败: {}", e.getMessage(), e);
            throw new RuntimeException("获取可用卡券模板失败", e);
        }
    }

    @Override
    public CouponTemplateResponse getTemplateById(Integer id) {
        try {
            CouponTemplate template = couponTemplateMapper.selectById(id);
            if (template == null) {
                throw new IllegalArgumentException("卡券模板不存在");
            }
            return convertToResponse(template);
        } catch (IllegalArgumentException e) {
            logger.warn("获取卡券模板失败: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("获取卡券模板失败: {}", e.getMessage(), e);
            throw new RuntimeException("获取卡券模板失败", e);
        }
    }

    @Override
    public CouponTemplateResponse createTemplate(CouponTemplateRequest request) {
        try {
            CouponTemplate template = new CouponTemplate();
            template.setName(request.getName());
            template.setType(request.getType());
            template.setFaceValue(request.getFaceValue());
            template.setActualAmount(request.getActualAmount());
            template.setGiveAmount(request.getGiveAmount() != null ? request.getGiveAmount() : java.math.BigDecimal.ZERO);
            template.setPeriodDays(request.getPeriodDays() != null ? request.getPeriodDays() : 0);
            template.setTimes(request.getTimes() != null ? request.getTimes() : 0);
            template.setDescription(request.getDescription());
            template.setStatus(request.getStatus() != null ? request.getStatus() : "ACTIVE");

            couponTemplateMapper.insert(template);
            logger.info("创建卡券模板成功: {}", template.getName());
            return convertToResponse(template);
        } catch (Exception e) {
            logger.error("创建卡券模板失败: {}", e.getMessage(), e);
            throw new RuntimeException("创建卡券模板失败", e);
        }
    }

    @Override
    public CouponTemplateResponse updateTemplate(CouponTemplateRequest request) {
        try {
            CouponTemplate template = couponTemplateMapper.selectById(request.getId());
            if (template == null) {
                throw new IllegalArgumentException("卡券模板不存在");
            }

            template.setName(request.getName());
            template.setType(request.getType());
            template.setFaceValue(request.getFaceValue());
            template.setActualAmount(request.getActualAmount());
            template.setGiveAmount(request.getGiveAmount() != null ? request.getGiveAmount() : java.math.BigDecimal.ZERO);
            template.setPeriodDays(request.getPeriodDays() != null ? request.getPeriodDays() : 0);
            template.setTimes(request.getTimes() != null ? request.getTimes() : 0);
            template.setDescription(request.getDescription());
            template.setStatus(request.getStatus());

            couponTemplateMapper.update(template);
            logger.info("更新卡券模板成功: {}", template.getName());
            return convertToResponse(template);
        } catch (IllegalArgumentException e) {
            logger.warn("更新卡券模板失败: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("更新卡券模板失败: {}", e.getMessage(), e);
            throw new RuntimeException("更新卡券模板失败", e);
        }
    }

    @Override
    public boolean deleteTemplate(Integer id) {
        try {
            CouponTemplate template = couponTemplateMapper.selectById(id);
            if (template == null) {
                throw new IllegalArgumentException("卡券模板不存在");
            }

            couponTemplateMapper.delete(id);
            logger.info("删除卡券模板成功: {}", template.getName());
            return true;
        } catch (IllegalArgumentException e) {
            logger.warn("删除卡券模板失败: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            logger.error("删除卡券模板失败: {}", e.getMessage(), e);
            throw new RuntimeException("删除卡券模板失败", e);
        }
    }

    private CouponTemplateResponse convertToResponse(CouponTemplate template) {
        CouponTemplateResponse response = new CouponTemplateResponse();
        response.setId(template.getId());
        response.setName(template.getName());
        response.setType(template.getType());
        response.setFaceValue(template.getFaceValue());
        response.setActualAmount(template.getActualAmount());
        response.setGiveAmount(template.getGiveAmount());
        response.setPeriodDays(template.getPeriodDays());
        response.setTimes(template.getTimes());
        response.setDescription(template.getDescription());
        response.setStatus(template.getStatus());
        response.setCreateTime(template.getCreateTime());
        return response;
    }
}