package com.isport.mapper;

import com.isport.model.entity.Court;
import java.util.List;

public interface CourtMapper {
    List<Court> selectAll();
    List<Court> selectByShopId(String shopId);
    Court selectById(String id);
    Court selectByShopIdAndCourtId(String shopId, String courtId);
    int insert(Court court);
    int update(Court court);
    int delete(Integer id);
}
