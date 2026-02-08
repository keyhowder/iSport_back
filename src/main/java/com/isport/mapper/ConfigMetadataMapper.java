package com.isport.mapper;

import com.isport.model.entity.ConfigMetadata;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ConfigMetadataMapper {
    int insert(ConfigMetadata configMetadata);
    int update(ConfigMetadata configMetadata);
    int deleteByCode(@Param("code") String code);
    ConfigMetadata selectByCode(@Param("code") String code);
    List<ConfigMetadata> selectAll();
    List<ConfigMetadata> selectByCategory(@Param("category") String category);
    List<ConfigMetadata> selectByStatus(@Param("status") String status);
}