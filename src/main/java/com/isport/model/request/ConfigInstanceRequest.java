package com.isport.model.request;

import jakarta.validation.constraints.NotBlank;

public class ConfigInstanceRequest {
    private Integer id;
    
    @NotBlank(message = "配置元数据编码不能为空")
    private String metadataCode;
    
    @NotBlank(message = "配置实例名称不能为空")
    private String name;
    
    private String description;
    
    @NotBlank(message = "配置数据不能为空")
    private String configData;
    
    private String status;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getMetadataCode() {
        return metadataCode;
    }

    public void setMetadataCode(String metadataCode) {
        this.metadataCode = metadataCode;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getConfigData() {
        return configData;
    }

    public void setConfigData(String configData) {
        this.configData = configData;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}