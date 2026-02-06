package com.isport.service.impl;

import com.isport.mapper.ContentMapper;
import com.isport.model.entity.Content;
import com.isport.service.ContentService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ContentServiceImpl implements ContentService {
    
    private static final Logger logger = LoggerFactory.getLogger(ContentServiceImpl.class);
    
    @Autowired
    private ContentMapper contentMapper;
    
    @Override
    public List<Content> getHomePageData() {
        logger.info("Getting home page data");
        List<Content> homeData = contentMapper.findByTypeOrderByIdDesc("home");
        logger.info("Found {} home page content items", homeData.size());
        return homeData;
    }
    
    @Override
    public List<Content> getContentByType(String type) {
        logger.info("Getting content by type: {}", type);
        List<Content> contentList;
        if (type == null) {
            contentList = contentMapper.findAll();
            logger.info("Found {} content items (all)", contentList.size());
        } else {
            contentList = contentMapper.findByTypeOrderByIdDesc(type);
            logger.info("Found {} content items for type: {}", contentList.size(), type);
        }
        return contentList;
    }
    
    @Override
    public Content saveContent(Content content) {
        logger.info("Saving content: {}", content);
        int result = contentMapper.insert(content);
        logger.info("Save operation result: {}", result);
        return content;
    }
    
    @Override
    public void deleteContent(Long id) {
        logger.info("Deleting content with id: {}", id);
        int result = contentMapper.deleteById(id);
        logger.info("Delete operation result: {}", result);
    }
}