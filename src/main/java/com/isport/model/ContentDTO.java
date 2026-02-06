package com.isport.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class ContentDTO {
    
    @NotBlank(message = "Type cannot be blank")
    @Size(max = 50, message = "Type length cannot exceed 50 characters")
    private String type;
    
    @NotBlank(message = "Data cannot be blank")
    private String data;
    
    // Getters and Setters
    public String getType() {
        return type;
    }
    
    public void setType(String type) {
        this.type = type;
    }
    
    public String getData() {
        return data;
    }
    
    public void setData(String data) {
        this.data = data;
    }
}