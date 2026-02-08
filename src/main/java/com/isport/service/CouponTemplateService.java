package com.isport.service;

import com.isport.model.entity.CouponTemplate;
import com.isport.model.request.CouponTemplateRequest;
import com.isport.model.response.CouponTemplateResponse;
import java.util.List;

public interface CouponTemplateService {
    List<CouponTemplateResponse> getAllTemplates();
    List<CouponTemplateResponse> getActiveTemplates();
    CouponTemplateResponse getTemplateById(Integer id);
    CouponTemplateResponse createTemplate(CouponTemplateRequest request);
    CouponTemplateResponse updateTemplate(CouponTemplateRequest request);
    boolean deleteTemplate(Integer id);
}