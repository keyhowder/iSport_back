package com.isport.service.impl;

import com.isport.common.BusinessException;
import com.isport.mapper.ConfigInstanceMapper;
import com.isport.mapper.ConfigMetadataMapper;
import com.isport.model.entity.ConfigInstance;
import com.isport.model.entity.ConfigMetadata;
import com.isport.model.request.ConfigInstanceRequest;
import com.isport.service.ConfigInstanceService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.Resource;
import java.util.List;

@Service
public class ConfigInstanceServiceImpl implements ConfigInstanceService {
    private static final Logger logger = LoggerFactory.getLogger(ConfigInstanceServiceImpl.class);

    @Resource
    private ConfigInstanceMapper configInstanceMapper;

    @Resource
    private ConfigMetadataMapper configMetadataMapper;

    @Override
    @Transactional
    public ConfigInstance createConfigInstance(ConfigInstanceRequest request) {
        try {
            // 检查配置元数据是否存在
            ConfigMetadata metadata = configMetadataMapper.selectByCode(request.getMetadataCode());
            if (metadata == null) {
                throw new BusinessException("配置元数据不存在: " + request.getMetadataCode());
            }

            // 创建配置实例
            ConfigInstance configInstance = new ConfigInstance();
            configInstance.setMetadataCode(request.getMetadataCode());
            configInstance.setName(request.getName());
            configInstance.setDescription(request.getDescription());
            configInstance.setConfigData(request.getConfigData());
            configInstance.setStatus(request.getStatus() != null ? request.getStatus() : "ACTIVE");

            int result = configInstanceMapper.insert(configInstance);
            if (result != 1) {
                throw new BusinessException("创建配置实例失败");
            }

            logger.info("创建配置实例成功: {}, 配置元数据: {}", request.getName(), request.getMetadataCode());
            return configInstanceMapper.selectById(configInstance.getId());
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            logger.error("创建配置实例异常: {}", e.getMessage(), e);
            throw new BusinessException("创建配置实例异常: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public ConfigInstance updateConfigInstance(ConfigInstanceRequest request) {
        try {
            // 检查配置实例是否存在
            ConfigInstance existing = configInstanceMapper.selectById(request.getId());
            if (existing == null) {
                throw new BusinessException("配置实例不存在: " + request.getId());
            }

            // 检查配置元数据是否存在
            ConfigMetadata metadata = configMetadataMapper.selectByCode(request.getMetadataCode());
            if (metadata == null) {
                throw new BusinessException("配置元数据不存在: " + request.getMetadataCode());
            }

            // 更新配置实例
            ConfigInstance configInstance = new ConfigInstance();
            configInstance.setId(request.getId());
            configInstance.setMetadataCode(request.getMetadataCode());
            configInstance.setName(request.getName());
            configInstance.setDescription(request.getDescription());
            configInstance.setConfigData(request.getConfigData());
            configInstance.setStatus(request.getStatus() != null ? request.getStatus() : "ACTIVE");

            int result = configInstanceMapper.update(configInstance);
            if (result != 1) {
                throw new BusinessException("更新配置实例失败");
            }

            logger.info("更新配置实例成功: {}, ID: {}", request.getName(), request.getId());
            return configInstanceMapper.selectById(request.getId());
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            logger.error("更新配置实例异常: {}", e.getMessage(), e);
            throw new BusinessException("更新配置实例异常: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public void deleteConfigInstance(Integer id) {
        try {
            // 检查配置实例是否存在
            ConfigInstance existing = configInstanceMapper.selectById(id);
            if (existing == null) {
                throw new BusinessException("配置实例不存在: " + id);
            }

            int result = configInstanceMapper.deleteById(id);
            if (result != 1) {
                throw new BusinessException("删除配置实例失败");
            }

            logger.info("删除配置实例成功: {}", id);
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            logger.error("删除配置实例异常: {}", e.getMessage(), e);
            throw new BusinessException("删除配置实例异常: " + e.getMessage());
        }
    }

    @Override
    public ConfigInstance getConfigInstanceById(Integer id) {
        try {
            ConfigInstance configInstance = configInstanceMapper.selectById(id);
            if (configInstance == null) {
                throw new BusinessException("配置实例不存在: " + id);
            }
            return configInstance;
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            logger.error("获取配置实例异常: {}", e.getMessage(), e);
            throw new BusinessException("获取配置实例异常: " + e.getMessage());
        }
    }

    @Override
    public List<ConfigInstance> getAllConfigInstances() {
        try {
            return configInstanceMapper.selectAll();
        } catch (Exception e) {
            logger.error("获取所有配置实例异常: {}", e.getMessage(), e);
            throw new BusinessException("获取所有配置实例异常: " + e.getMessage());
        }
    }

    @Override
    public List<ConfigInstance> getConfigInstancesByMetadataCode(String metadataCode) {
        try {
            // 检查配置元数据是否存在
            ConfigMetadata metadata = configMetadataMapper.selectByCode(metadataCode);
            if (metadata == null) {
                throw new BusinessException("配置元数据不存在: " + metadataCode);
            }
            return configInstanceMapper.selectByMetadataCode(metadataCode);
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            logger.error("根据配置元数据获取配置实例异常: {}", e.getMessage(), e);
            throw new BusinessException("根据配置元数据获取配置实例异常: " + e.getMessage());
        }
    }

    @Override
    public List<ConfigInstance> getConfigInstancesByStatus(String status) {
        try {
            return configInstanceMapper.selectByStatus(status);
        } catch (Exception e) {
            logger.error("根据状态获取配置实例异常: {}", e.getMessage(), e);
            throw new BusinessException("根据状态获取配置实例异常: " + e.getMessage());
        }
    }

    @Override
    public List<ConfigInstance> getConfigInstancesByMetadataCodeAndStatus(String metadataCode, String status) {
        try {
            // 检查配置元数据是否存在
            ConfigMetadata metadata = configMetadataMapper.selectByCode(metadataCode);
            if (metadata == null) {
                throw new BusinessException("配置元数据不存在: " + metadataCode);
            }
            return configInstanceMapper.selectByMetadataCodeAndStatus(metadataCode, status);
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            logger.error("根据配置元数据和状态获取配置实例异常: {}", e.getMessage(), e);
            throw new BusinessException("根据配置元数据和状态获取配置实例异常: " + e.getMessage());
        }
    }
}