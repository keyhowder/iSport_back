package com.isport.model.request;

import com.isport.model.BaseModel;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;

public class ReservationRequest extends BaseModel {
    private static final long serialVersionUID = 573914682L;
    
    @NotNull(message = "门店ID不能为空")
    private String shopId;
    
    @NotNull(message = "预约项不能为空")
    @Size(min = 1, message = "至少需要一个预约项")
    private List<ReservationItem> reservationItems;

    public String getShopId() {
        return shopId;
    }

    public void setShopId(String shopId) {
        this.shopId = shopId;
    }

    public List<ReservationItem> getReservationItems() {
        return reservationItems;
    }

    public void setReservationItems(List<ReservationItem> reservationItems) {
        this.reservationItems = reservationItems;
    }

    // 预约项类
    public static class ReservationItem {
        @NotNull(message = "场地ID不能为空")
        private String courtId;
        
        @NotNull(message = "业务日期不能为空")
        private String bizDate;
        
        @NotNull(message = "预约时段不能为空")
        private String bizHour;

        public String getCourtId() {
            return courtId;
        }

        public void setCourtId(String courtId) {
            this.courtId = courtId;
        }

        public String getBizDate() {
            return bizDate;
        }

        public void setBizDate(String bizDate) {
            this.bizDate = bizDate;
        }

        public String getBizHour() {
            return bizHour;
        }

        public void setBizHour(String bizHour) {
            this.bizHour = bizHour;
        }
    }
}