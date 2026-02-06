package com.isport.controller;

import com.isport.service.ContentService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class HelloWorldController {
    
    private static final Logger logger = LoggerFactory.getLogger(HelloWorldController.class);
    
    @Autowired
    private ContentService contentService;
    
    @GetMapping("/hello")
    public String helloWorld() {
        logger.info("Received request for /api/hello");
        String result = "Hello World from iSport Backend!";
        logger.info("Returning result: {}", result);
        return result;
    }
    
    @GetMapping("/greeting")
    public String greeting() {
        logger.info("Received request for /api/greeting");
        String result = "Welcome to iSport Backend Service!";
        logger.info("Returning result: {}", result);
        return result;
    }
    
    @GetMapping("/home")
    public Object homePage() {
        logger.info("Received request for /api/home");
        Object result = contentService.getHomePageData();
        logger.info("Returning home page data: {}", result);
        return result;
    }
}