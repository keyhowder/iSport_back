package com.isport.service;

import com.isport.model.entity.ConfigInstance;
import com.isport.model.request.ConfigInstanceRequest;

import java.util.List;

public interface ConfigInstanceService {
    /**
     * 创建配置实例
     */
    ConfigInstance createConfigInstance(ConfigInstanceRequest request);
    
    /**
     * 更新配置实例
     */
    ConfigInstance updateConfigInstance(ConfigInstanceRequest request);
    
    /**
     * 删除配置实例
     */
    void deleteConfigInstance(Integer id);
    
    /**
     * 根据ID获取配置实例
     */
    ConfigInstance getConfigInstanceById(Integer id);
    
    /**
     * 获取所有配置实例
     */
    List<ConfigInstance> getAllConfigInstances();
    
    /**
     * 根据配置元数据编码获取配置实例
     */
    List<ConfigInstance> getConfigInstancesByMetadataCode(String metadataCode);
    
    /**
     * 根据状态获取配置实例
     */
    List<ConfigInstance> getConfigInstancesByStatus(String status);
    
    /**
     * 根据配置元数据编码和状态获取配置实例
     */
    List<ConfigInstance> getConfigInstancesByMetadataCodeAndStatus(String metadataCode, String status);
}