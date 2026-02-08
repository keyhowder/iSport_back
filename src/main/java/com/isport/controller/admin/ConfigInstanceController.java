package com.isport.controller.admin;

import com.isport.common.Response;
import com.isport.model.entity.ConfigInstance;
import com.isport.model.request.ConfigInstanceRequest;
import com.isport.service.ConfigInstanceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/admin/config/instance")
@Tag(name = "配置实例管理", description = "配置实例的CRUD操作")
public class ConfigInstanceController {
    private static final Logger logger = LoggerFactory.getLogger(ConfigInstanceController.class);

    @Resource
    private ConfigInstanceService configInstanceService;

    @PostMapping
    @Operation(summary = "创建配置实例", description = "创建新的配置实例")
    public Response<ConfigInstance> createConfigInstance(@Valid @RequestBody ConfigInstanceRequest request) {
        try {
            logger.info("创建配置实例请求: {}", request.getName());
            ConfigInstance configInstance = configInstanceService.createConfigInstance(request);
            return Response.success("创建配置实例成功", configInstance);
        } catch (Exception e) {
            logger.error("创建配置实例失败: {}", e.getMessage());
            return Response.fail("创建配置实例失败: " + e.getMessage());
        }
    }

    @PutMapping
    @Operation(summary = "更新配置实例", description = "更新已有的配置实例")
    public Response<ConfigInstance> updateConfigInstance(@Valid @RequestBody ConfigInstanceRequest request) {
        try {
            logger.info("更新配置实例请求: {}, ID: {}", request.getName(), request.getId());
            ConfigInstance configInstance = configInstanceService.updateConfigInstance(request);
            return Response.success("更新配置实例成功", configInstance);
        } catch (Exception e) {
            logger.error("更新配置实例失败: {}", e.getMessage());
            return Response.fail("更新配置实例失败: " + e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除配置实例", description = "根据ID删除配置实例")
    public Response<Void> deleteConfigInstance(@PathVariable Integer id) {
        try {
            logger.info("删除配置实例请求: {}", id);
            configInstanceService.deleteConfigInstance(id);
            return Response.success("删除配置实例成功", null);
        } catch (Exception e) {
            logger.error("删除配置实例失败: {}", e.getMessage());
            return Response.fail("删除配置实例失败: " + e.getMessage());
        }
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取配置实例", description = "根据ID获取配置实例详情")
    public Response<ConfigInstance> getConfigInstanceById(@PathVariable Integer id) {
        try {
            logger.info("获取配置实例请求: {}", id);
            ConfigInstance configInstance = configInstanceService.getConfigInstanceById(id);
            return Response.success("获取配置实例成功", configInstance);
        } catch (Exception e) {
            logger.error("获取配置实例失败: {}", e.getMessage());
            return Response.fail("获取配置实例失败: " + e.getMessage());
        }
    }

    @GetMapping
    @Operation(summary = "获取所有配置实例", description = "获取所有配置实例列表")
    public Response<List<ConfigInstance>> getAllConfigInstances() {
        try {
            logger.info("获取所有配置实例请求");
            List<ConfigInstance> configInstanceList = configInstanceService.getAllConfigInstances();
            return Response.success("获取所有配置实例成功", configInstanceList);
        } catch (Exception e) {
            logger.error("获取所有配置实例失败: {}", e.getMessage());
            return Response.fail("获取所有配置实例失败: " + e.getMessage());
        }
    }

    @GetMapping("/metadata/{metadataCode}")
    @Operation(summary = "根据配置元数据获取配置实例", description = "根据配置元数据编码获取配置实例列表")
    public Response<List<ConfigInstance>> getConfigInstancesByMetadataCode(@PathVariable String metadataCode) {
        try {
            logger.info("根据配置元数据获取配置实例请求: {}", metadataCode);
            List<ConfigInstance> configInstanceList = configInstanceService.getConfigInstancesByMetadataCode(metadataCode);
            return Response.success("根据配置元数据获取配置实例成功", configInstanceList);
        } catch (Exception e) {
            logger.error("根据配置元数据获取配置实例失败: {}", e.getMessage());
            return Response.fail("根据配置元数据获取配置实例失败: " + e.getMessage());
        }
    }

    @GetMapping("/status/{status}")
    @Operation(summary = "根据状态获取配置实例", description = "根据状态获取配置实例列表")
    public Response<List<ConfigInstance>> getConfigInstancesByStatus(@PathVariable String status) {
        try {
            logger.info("根据状态获取配置实例请求: {}", status);
            List<ConfigInstance> configInstanceList = configInstanceService.getConfigInstancesByStatus(status);
            return Response.success("根据状态获取配置实例成功", configInstanceList);
        } catch (Exception e) {
            logger.error("根据状态获取配置实例失败: {}", e.getMessage());
            return Response.fail("根据状态获取配置实例失败: " + e.getMessage());
        }
    }

    @GetMapping("/metadata/{metadataCode}/status/{status}")
    @Operation(summary = "根据配置元数据和状态获取配置实例", description = "根据配置元数据编码和状态获取配置实例列表")
    public Response<List<ConfigInstance>> getConfigInstancesByMetadataCodeAndStatus(@PathVariable String metadataCode, @PathVariable String status) {
        try {
            logger.info("根据配置元数据和状态获取配置实例请求: {}, {}", metadataCode, status);
            List<ConfigInstance> configInstanceList = configInstanceService.getConfigInstancesByMetadataCodeAndStatus(metadataCode, status);
            return Response.success("根据配置元数据和状态获取配置实例成功", configInstanceList);
        } catch (Exception e) {
            logger.error("根据配置元数据和状态获取配置实例失败: {}", e.getMessage());
            return Response.fail("根据配置元数据和状态获取配置实例失败: " + e.getMessage());
        }
    }
}