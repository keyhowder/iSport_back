package com.isport.mapper;

import com.isport.model.entity.Content;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ContentMapper {
    
    // 查询所有内容
    List<Content> findAll();
    
    // 根据type查询内容
    List<Content> findByType(@Param("type") String type);
    
    // 根据type查询内容，按id降序排列
    List<Content> findByTypeOrderByIdDesc(@Param("type") String type);
    
    // 保存内容
    int insert(Content content);
    
    // 删除内容
    int deleteById(@Param("id") Long id);
}