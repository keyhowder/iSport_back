package com.isport.service.impl;

import com.isport.mapper.CourtMapper;
import com.isport.model.entity.Court;
import com.isport.service.CourtService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class CourtServiceImpl implements CourtService {

    @Autowired
    private CourtMapper courtMapper;

    @Override
    public List<Court> getAllCourts() {
        return courtMapper.selectAll();
    }

    @Override
    public List<Court> getCourtsByShopId(String shopId) {
        return courtMapper.selectByShopId(shopId);
    }

    @Override
    public Court getCourtById(String courtId) {
        return courtMapper.selectById(courtId);
    }

    @Override
    public Court getCourtByShopIdAndCourtId(String shopId, String courtId) {
        return courtMapper.selectByShopIdAndCourtId(shopId, courtId);
    }
}
