package com.isport.mapper;

import com.isport.model.entity.ConfigInstance;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ConfigInstanceMapper {
    int insert(ConfigInstance configInstance);
    int update(ConfigInstance configInstance);
    int deleteById(@Param("id") Integer id);
    ConfigInstance selectById(@Param("id") Integer id);
    List<ConfigInstance> selectAll();
    List<ConfigInstance> selectByMetadataCode(@Param("metadataCode") String metadataCode);
    List<ConfigInstance> selectByStatus(@Param("status") String status);
    List<ConfigInstance> selectByMetadataCodeAndStatus(@Param("metadataCode") String metadataCode, @Param("status") String status);
}