package com.isport.model.request;

import com.isport.model.BaseModel;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public class MyReservationsRequest extends BaseModel {
    private static final long serialVersionUID = 87654321L;
    
    @NotNull(message = "门店ID不能为空")
    private String shopId;
    
    private LocalDate startDate;
    
    private LocalDate endDate;
    
    private Integer pageNum = 1;
    
    private Integer pageSize = 10;

    public String getShopId() {
        return shopId;
    }

    public void setShopId(String shopId) {
        this.shopId = shopId;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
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