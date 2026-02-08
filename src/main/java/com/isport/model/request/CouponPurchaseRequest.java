package com.isport.model.request;

import jakarta.validation.constraints.NotNull;

public class CouponPurchaseRequest {
    @NotNull(message = "卡券模板ID不能为空")
    private Integer templateId;

    public Integer getTemplateId() {
        return templateId;
    }

    public void setTemplateId(Integer templateId) {
        this.templateId = templateId;
    }
}