package com.isport.mapper;

import com.isport.model.Court;
import java.util.List;

public interface CourtMapper {
    List<Court> selectAll();
    Court selectById(Integer id);
    int insert(Court court);
    int update(Court court);
    int delete(Integer id);
}
