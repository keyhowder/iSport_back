package com.isport.mapper;

import com.isport.model.entity.CouponTemplate;
import java.util.List;

public interface CouponTemplateMapper {
    List<CouponTemplate> selectAll();
    List<CouponTemplate> selectActive();
    CouponTemplate selectById(Integer id);
    int insert(CouponTemplate couponTemplate);
    int update(CouponTemplate couponTemplate);
    int delete(Integer id);
}