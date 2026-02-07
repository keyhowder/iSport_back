package com.isport.model.request;

import com.isport.model.BaseModel;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

public class ReservationRequest extends BaseModel {
    private static final long serialVersionUID = 573914682L;
    @NotNull(message = "门店ID不能为空")
    private String shopId;
    
    @NotNull(message = "场地ID不能为空")
    private String courtId;
    
    @NotNull(message = "开始时间不能为空")
    private LocalDateTime startTime;
    
    @NotNull(message = "结束时间不能为空")
    private LocalDateTime endTime;

    public String getCourtId() {
        return courtId;
    }

    public void setCourtId(String courtId) {
        this.courtId = courtId;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalDateTime startTime) {
        this.startTime = startTime;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }

    public void setEndTime(LocalDateTime endTime) {
        this.endTime = endTime;
    }

    public String getShopId() {
        return shopId;
    }

    public void setShopId(String shopId) {
        this.shopId = shopId;
    }
}