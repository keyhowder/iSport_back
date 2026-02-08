package com.isport.model.response;

import com.isport.model.BaseModel;

public class ReservationListResponse extends BaseModel {
    private static final long serialVersionUID = 123456789L;
    private String shopId;
    private String courtId;
    private String bizDate;
    private Integer bizHour;
    private boolean mine;
    private String userAvatar;

    public String getShopId() {
        return shopId;
    }

    public void setShopId(String shopId) {
        this.shopId = shopId;
    }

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

    public Integer getBizHour() {
        return bizHour;
    }

    public void setBizHour(Integer bizHour) {
        this.bizHour = bizHour;
    }

    public boolean isMine() {
        return mine;
    }

    public void setMine(boolean mine) {
        this.mine = mine;
    }

    public String getUserAvatar() {
        return userAvatar;
    }

    public void setUserAvatar(String userAvatar) {
        this.userAvatar = userAvatar;
    }
}
