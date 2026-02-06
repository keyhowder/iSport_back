package com.isport.service;

import com.isport.model.entity.Court;
import java.util.List;

public interface CourtService {
    List<Court> getAllCourts();
    Court getCourtById(String courtId);
}
