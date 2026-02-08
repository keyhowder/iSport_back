package com.isport.service.impl;

import com.isport.common.BusinessException;
import com.isport.mapper.ConfigMetadataMapper;
import com.isport.model.entity.ConfigMetadata;
import com.isport.model.request.ConfigMetadataRequest;
import com.isport.service.ConfigMetadataService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.Resource;
import java.util.List;

@Service
public class ConfigMetadataServiceImpl implements ConfigMetadataService {
    private static final Logger logger = LoggerFactory.getLogger(ConfigMetadataServiceImpl.class);

    @Resource
    private ConfigMetadataMapper configMetadataMapper;

    @Override
    @Transactional
    public ConfigMetadata createConfigMetadata(ConfigMetadataRequest request) {
        try {
            // 检查配置编码是否已存在
            ConfigMetadata existing = configMetadataMapper.selectByCode(request.getCode());
            if (existing != null) {
                throw new BusinessException("配置编码已存在: " + request.getCode());
            }

            // 创建配置元数据
            ConfigMetadata configMetadata = new ConfigMetadata();
            configMetadata.setCode(request.getCode());
            configMetadata.setName(request.getName());
            configMetadata.setDescription(request.getDescription());
            configMetadata.setDataStructure(request.getDataStructure());
            configMetadata.setCategory(request.getCategory());
            configMetadata.setStatus(request.getStatus() != null ? request.getStatus() : "ACTIVE");

            int result = configMetadataMapper.insert(configMetadata);
            if (result != 1) {
                throw new BusinessException("创建配置元数据失败");
            }

            logger.info("创建配置元数据成功: {}", request.getCode());
            return configMetadataMapper.selectByCode(request.getCode());
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            logger.error("创建配置元数据异常: {}", e.getMessage(), e);
            throw new BusinessException("创建配置元数据异常: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public ConfigMetadata updateConfigMetadata(ConfigMetadataRequest request) {
        try {
            // 检查配置编码是否存在
            ConfigMetadata existing = configMetadataMapper.selectByCode(request.getCode());
            if (existing == null) {
                throw new BusinessException("配置编码不存在: " + request.getCode());
            }

            // 更新配置元数据
            ConfigMetadata configMetadata = new ConfigMetadata();
            configMetadata.setCode(request.getCode());
            configMetadata.setName(request.getName());
            configMetadata.setDescription(request.getDescription());
            configMetadata.setDataStructure(request.getDataStructure());
            configMetadata.setCategory(request.getCategory());
            configMetadata.setStatus(request.getStatus() != null ? request.getStatus() : "ACTIVE");

            int result = configMetadataMapper.update(configMetadata);
            if (result != 1) {
                throw new BusinessException("更新配置元数据失败");
            }

            logger.info("更新配置元数据成功: {}", request.getCode());
            return configMetadataMapper.selectByCode(request.getCode());
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            logger.error("更新配置元数据异常: {}", e.getMessage(), e);
            throw new BusinessException("更新配置元数据异常: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public void deleteConfigMetadata(String code) {
        try {
            // 检查配置编码是否存在
            ConfigMetadata existing = configMetadataMapper.selectByCode(code);
            if (existing == null) {
                throw new BusinessException("配置编码不存在: " + code);
            }

            int result = configMetadataMapper.deleteByCode(code);
            if (result != 1) {
                throw new BusinessException("删除配置元数据失败");
            }

            logger.info("删除配置元数据成功: {}", code);
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            logger.error("删除配置元数据异常: {}", e.getMessage(), e);
            throw new BusinessException("删除配置元数据异常: " + e.getMessage());
        }
    }

    @Override
    public ConfigMetadata getConfigMetadataByCode(String code) {
        try {
            ConfigMetadata configMetadata = configMetadataMapper.selectByCode(code);
            if (configMetadata == null) {
                throw new BusinessException("配置编码不存在: " + code);
            }
            return configMetadata;
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            logger.error("获取配置元数据异常: {}", e.getMessage(), e);
            throw new BusinessException("获取配置元数据异常: " + e.getMessage());
        }
    }

    @Override
    public List<ConfigMetadata> getAllConfigMetadata() {
        try {
            return configMetadataMapper.selectAll();
        } catch (Exception e) {
            logger.error("获取所有配置元数据异常: {}", e.getMessage(), e);
            throw new BusinessException("获取所有配置元数据异常: " + e.getMessage());
        }
    }

    @Override
    public List<ConfigMetadata> getConfigMetadataByCategory(String category) {
        try {
            return configMetadataMapper.selectByCategory(category);
        } catch (Exception e) {
            logger.error("根据分类获取配置元数据异常: {}", e.getMessage(), e);
            throw new BusinessException("根据分类获取配置元数据异常: " + e.getMessage());
        }
    }

    @Override
    public List<ConfigMetadata> getConfigMetadataByStatus(String status) {
        try {
            return configMetadataMapper.selectByStatus(status);
        } catch (Exception e) {
            logger.error("根据状态获取配置元数据异常: {}", e.getMessage(), e);
            throw new BusinessException("根据状态获取配置元数据异常: " + e.getMessage());
        }
    }
}