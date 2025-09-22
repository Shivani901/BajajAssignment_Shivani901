package com.example.sqlassignment.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public class WebhookGenerationResponse {
    
    @JsonProperty("webhook")
    private String webhookUrl;
    
    @JsonProperty("accessToken")
    private String accessToken;
    
    public WebhookGenerationResponse() {}
    
    public WebhookGenerationResponse(String webhookUrl, String accessToken) {
        this.webhookUrl = webhookUrl;
        this.accessToken = accessToken;
    }
    
    public String getWebhookUrl() {
        return webhookUrl;
    }
    
    public void setWebhookUrl(String webhookUrl) {
        this.webhookUrl = webhookUrl;
    }
    
    public String getAccessToken() {
        return accessToken;
    }
    
    public void setAccessToken(String accessToken) {
        this.accessToken = accessToken;
    }
    
    @Override
    public String toString() {
        return "WebhookGenerationResponse{" +
                "webhookUrl='" + webhookUrl + '\'' +
                ", accessToken='" + (accessToken != null ? "***" : "null") + '\'' +
                '}';
    }
}
