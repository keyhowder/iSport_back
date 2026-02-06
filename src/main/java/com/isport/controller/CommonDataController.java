package com.isport.controller;

import com.isport.model.Content;
import com.isport.model.ContentDTO;
import com.isport.service.ContentService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/data")
public class CommonDataController {
    
    private static final Logger logger = LoggerFactory.getLogger(CommonDataController.class);
    
    @Autowired
    private ContentService contentService;
    
    // 获取所有内容
    @GetMapping("/list")
    public List<Content> getAllContent() {
        logger.info("Getting all content");
        List<Content> contentList = contentService.getContentByType(null);
        logger.info("Found {} content items", contentList.size());
        return contentList;
    }
    
    // 根据类型获取内容
    @GetMapping("/list/{type}")
    public List<Content> getContentByType(@PathVariable String type) {
        logger.info("Getting content by type: {}", type);
        List<Content> contentList = contentService.getContentByType(type);
        logger.info("Found {} content items for type: {}", contentList.size(), type);
        return contentList;
    }
    
    // 创建新内容
    @PostMapping("/create")
    public Content createContent(@Valid @RequestBody Content content) {
        logger.info("Creating content: {}", content);
        Content createdContent = contentService.saveContent(content);
        logger.info("Created content: {}", createdContent);
        return createdContent;
    }
    
    // 更新内容
    @PutMapping("/update")
    public Content updateContent(@Valid @RequestBody Content content) {
        logger.info("Updating content: {}", content);
        Content updatedContent = contentService.saveContent(content);
        logger.info("Updated content: {}", updatedContent);
        return updatedContent;
    }
    
    // 使用DTO创建新内容（示例）
    @PostMapping("/create/dto")
    public Content createContentWithDTO(@Valid @RequestBody ContentDTO contentDTO) {
        logger.info("Creating content with DTO: {}", contentDTO);
        Content content = new Content();
        content.setType(contentDTO.getType());
        content.setData(contentDTO.getData());
        Content createdContent = contentService.saveContent(content);
        logger.info("Created content: {}", createdContent);
        return createdContent;
    }
    
    // 删除内容
    @DeleteMapping("/delete/{id}")
    public String deleteContent(@PathVariable Long id) {
        logger.info("Deleting content with id: {}", id);
        contentService.deleteContent(id);
        logger.info("Deleted content with id: {}", id);
        return "Content deleted successfully";
    }
}