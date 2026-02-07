package com.isport.service;

import com.isport.model.entity.Court;
import java.util.List;

public interface CourtService {
    List<Court> getAllCourts();
    List<Court> getCourtsByShopId(String shopId);
    Court getCourtById(String courtId);
    Court getCourtByShopIdAndCourtId(String shopId, String courtId);
}
