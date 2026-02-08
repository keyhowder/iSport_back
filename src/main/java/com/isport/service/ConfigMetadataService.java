package com.isport.service;

import com.isport.model.entity.ConfigMetadata;
import com.isport.model.request.ConfigMetadataRequest;

import java.util.List;

public interface ConfigMetadataService {
    /**
     * 创建配置元数据
     */
    ConfigMetadata createConfigMetadata(ConfigMetadataRequest request);
    
    /**
     * 更新配置元数据
     */
    ConfigMetadata updateConfigMetadata(ConfigMetadataRequest request);
    
    /**
     * 删除配置元数据
     */
    void deleteConfigMetadata(String code);
    
    /**
     * 根据编码获取配置元数据
     */
    ConfigMetadata getConfigMetadataByCode(String code);
    
    /**
     * 获取所有配置元数据
     */
    List<ConfigMetadata> getAllConfigMetadata();
    
    /**
     * 根据分类获取配置元数据
     */
    List<ConfigMetadata> getConfigMetadataByCategory(String category);
    
    /**
     * 根据状态获取配置元数据
     */
    List<ConfigMetadata> getConfigMetadataByStatus(String status);
}