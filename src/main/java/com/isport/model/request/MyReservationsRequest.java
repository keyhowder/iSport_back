package com.isport.model.request;

import com.isport.model.BaseModel;
import jakarta.validation.constraints.NotNull;

public class MyReservationsRequest extends BaseModel {
    private static final long serialVersionUID = 87654321L;
    
    @NotNull(message = "门店ID不能为空")
    private String shopId;
    
    @NotNull(message = "预约类型不能为空")
    private String reservationType; // RESERVED(已预约), FINISHED（已完成）
    
    private String bizDate; // 默认是今天
    
    private Integer pageNum = 1;
    
    private Integer pageSize = 10;

    public String getShopId() {
        return shopId;
    }

    public void setShopId(String shopId) {
        this.shopId = shopId;
    }

    public String getReservationType() {
        return reservationType;
    }

    public void setReservationType(String reservationType) {
        this.reservationType = reservationType;
    }

    public String getBizDate() {
        return bizDate;
    }

    public void setBizDate(String bizDate) {
        this.bizDate = bizDate;
    }

    public Integer getPageNum() {
        return pageNum;
    }

    public void setPageNum(Integer pageNum) {
        this.pageNum = pageNum != null && pageNum > 0 ? pageNum : 1;
    }

    public Integer getPageSize() {
        return pageSize;
    }

    public void setPageSize(Integer pageSize) {
        this.pageSize = pageSize != null && pageSize > 0 ? pageSize : 10;
    }
}