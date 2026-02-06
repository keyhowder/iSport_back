package com.isport.service;

import com.isport.model.entity.Content;

import java.util.List;

public interface ContentService {
    
    // 获取首页数据
    List<Content> getHomePageData();
    
    // 根据类型获取数据
    List<Content> getContentByType(String type);
    
    // 保存内容
    Content saveContent(Content content);
    
    // 删除内容
    void deleteContent(Long id);
}