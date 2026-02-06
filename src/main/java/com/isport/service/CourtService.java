package com.isport.service;

import com.isport.model.Court;
import java.util.List;

public interface CourtService {
    List<Court> getAllCourts();
    Court getCourtById(Integer id);
}
