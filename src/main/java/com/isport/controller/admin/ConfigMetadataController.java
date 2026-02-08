package com.isport.controller.admin;

import com.isport.common.Response;
import com.isport.model.entity.ConfigMetadata;
import com.isport.model.request.ConfigMetadataRequest;
import com.isport.service.ConfigMetadataService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/admin/config/metadata")
@Tag(name = "配置元数据管理", description = "配置元数据的CRUD操作")
public class ConfigMetadataController {
    private static final Logger logger = LoggerFactory.getLogger(ConfigMetadataController.class);

    @Resource
    private ConfigMetadataService configMetadataService;

    @PostMapping
    @Operation(summary = "创建配置元数据", description = "创建新的配置元数据")
    public Response<ConfigMetadata> createConfigMetadata(@Valid @RequestBody ConfigMetadataRequest request) {
        try {
            logger.info("创建配置元数据请求: {}", request.getCode());
            ConfigMetadata configMetadata = configMetadataService.createConfigMetadata(request);
            return Response.success("创建配置元数据成功", configMetadata);
        } catch (Exception e) {
            logger.error("创建配置元数据失败: {}", e.getMessage());
            return Response.fail("创建配置元数据失败: " + e.getMessage());
        }
    }

    @PutMapping
    @Operation(summary = "更新配置元数据", description = "更新已有的配置元数据")
    public Response<ConfigMetadata> updateConfigMetadata(@Valid @RequestBody ConfigMetadataRequest request) {
        try {
            logger.info("更新配置元数据请求: {}", request.getCode());
            ConfigMetadata configMetadata = configMetadataService.updateConfigMetadata(request);
            return Response.success("更新配置元数据成功", configMetadata);
        } catch (Exception e) {
            logger.error("更新配置元数据失败: {}", e.getMessage());
            return Response.fail("更新配置元数据失败: " + e.getMessage());
        }
    }

    @DeleteMapping("/{code}")
    @Operation(summary = "删除配置元数据", description = "根据编码删除配置元数据")
    public Response<Void> deleteConfigMetadata(@PathVariable String code) {
        try {
            logger.info("删除配置元数据请求: {}", code);
            configMetadataService.deleteConfigMetadata(code);
            return Response.success("删除配置元数据成功", null);
        } catch (Exception e) {
            logger.error("删除配置元数据失败: {}", e.getMessage());
            return Response.fail("删除配置元数据失败: " + e.getMessage());
        }
    }

    @GetMapping("/{code}")
    @Operation(summary = "获取配置元数据", description = "根据编码获取配置元数据详情")
    public Response<ConfigMetadata> getConfigMetadataByCode(@PathVariable String code) {
        try {
            logger.info("获取配置元数据请求: {}", code);
            ConfigMetadata configMetadata = configMetadataService.getConfigMetadataByCode(code);
            return Response.success("获取配置元数据成功", configMetadata);
        } catch (Exception e) {
            logger.error("获取配置元数据失败: {}", e.getMessage());
            return Response.fail("获取配置元数据失败: " + e.getMessage());
        }
    }

    @GetMapping
    @Operation(summary = "获取所有配置元数据", description = "获取所有配置元数据列表")
    public Response<List<ConfigMetadata>> getAllConfigMetadata() {
        try {
            logger.info("获取所有配置元数据请求");
            List<ConfigMetadata> configMetadataList = configMetadataService.getAllConfigMetadata();
            return Response.success("获取所有配置元数据成功", configMetadataList);
        } catch (Exception e) {
            logger.error("获取所有配置元数据失败: {}", e.getMessage());
            return Response.fail("获取所有配置元数据失败: " + e.getMessage());
        }
    }

    @GetMapping("/category/{category}")
    @Operation(summary = "根据分类获取配置元数据", description = "根据分类获取配置元数据列表")
    public Response<List<ConfigMetadata>> getConfigMetadataByCategory(@PathVariable String category) {
        try {
            logger.info("根据分类获取配置元数据请求: {}", category);
            List<ConfigMetadata> configMetadataList = configMetadataService.getConfigMetadataByCategory(category);
            return Response.success("根据分类获取配置元数据成功", configMetadataList);
        } catch (Exception e) {
            logger.error("根据分类获取配置元数据失败: {}", e.getMessage());
            return Response.fail("根据分类获取配置元数据失败: " + e.getMessage());
        }
    }

    @GetMapping("/status/{status}")
    @Operation(summary = "根据状态获取配置元数据", description = "根据状态获取配置元数据列表")
    public Response<List<ConfigMetadata>> getConfigMetadataByStatus(@PathVariable String status) {
        try {
            logger.info("根据状态获取配置元数据请求: {}", status);
            List<ConfigMetadata> configMetadataList = configMetadataService.getConfigMetadataByStatus(status);
            return Response.success("根据状态获取配置元数据成功", configMetadataList);
        } catch (Exception e) {
            logger.error("根据状态获取配置元数据失败: {}", e.getMessage());
            return Response.fail("根据状态获取配置元数据失败: " + e.getMessage());
        }
    }
}