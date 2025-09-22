package com.example.sqlassignment.service;

import com.example.sqlassignment.dto.FinalQueryRequest;
import com.example.sqlassignment.dto.WebhookGenerationRequest;
import com.example.sqlassignment.dto.WebhookGenerationResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import jakarta.annotation.PostConstruct;

@Service
@ConditionalOnProperty(name = "webhook.enabled", havingValue = "true", matchIfMissing = true)
public class WebhookService {

    private static final Logger logger = LoggerFactory.getLogger(WebhookService.class);

    // User details
    private static final String NAME = "Shivani Kewat";
    private static final String REG_NO = "105";
    private static final String EMAIL = "shivanikewat90@gmail.com";

    // API URLs
    private static final String WEBHOOK_GENERATE_URL = "https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA";
    private static final String WEBHOOK_SUBMIT_URL = "https://bfhldevapigw.healthrx.co.in/hiring/testWebhook/JAVA";

    private final RestTemplate restTemplate;
    private String accessToken;
    private String webhookUrl;

    public WebhookService() {
        this.restTemplate = new RestTemplate();
    }

    @PostConstruct
    public void initializeWebhookFlow() {
        logger.info("=== Starting Webhook Flow on Application Startup ===");
        logger.info("User: {}", NAME);
        logger.info("Registration Number: {}", REG_NO);
        logger.info("Email: {}", EMAIL);

        // Step 1: Generate webhook
        generateWebhook();

        // Step 2: Use registration number as token
        this.accessToken = REG_NO; // ✅ Fixed token assignment

        logger.info("Using access token as registration number: {}", accessToken);

        // Step 3: Submit SQL query for Question 1
        String sqlQuery = getSqlQueryForQuestion1();
        submitFinalQuery(sqlQuery);
    }

    private void generateWebhook() {
        try {
            logger.info("=== Step 1: Generating Webhook ===");

            WebhookGenerationRequest request = new WebhookGenerationRequest(NAME, REG_NO, EMAIL);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<WebhookGenerationRequest> requestEntity = new HttpEntity<>(request, headers);

            logger.info("Sending request to: {}", WEBHOOK_GENERATE_URL);
            logger.info("Request payload: {}", request);

            ResponseEntity<WebhookGenerationResponse> response = restTemplate.postForEntity(
                    WEBHOOK_GENERATE_URL, requestEntity, WebhookGenerationResponse.class);

            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                WebhookGenerationResponse responseBody = response.getBody();
                this.webhookUrl = responseBody.getWebhookUrl();
                logger.info("Webhook generation successful!");
                logger.info("Webhook URL: {}", webhookUrl);
            } else {
                logger.error("Failed to generate webhook. Status: {}, Body: {}",
                        response.getStatusCode(), response.getBody());
            }

        } catch (Exception e) {
            logger.error("Error generating webhook: {}", e.getMessage(), e);
        }
    }

    private void submitFinalQuery(String sqlQuery) {
        try {
            logger.info("=== Step 2: Submitting Final SQL Query ===");

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(accessToken); // ✅ Use token here

            FinalQueryRequest request = new FinalQueryRequest(sqlQuery);
            HttpEntity<FinalQueryRequest> requestEntity = new HttpEntity<>(request, headers);

            logger.info("Sending query to: {}", WEBHOOK_SUBMIT_URL);
            logger.info("SQL Query: {}", sqlQuery);

            ResponseEntity<String> response = restTemplate.postForEntity(
                    WEBHOOK_SUBMIT_URL, requestEntity, String.class);

            logger.info("Submission Status: {}", response.getStatusCode());
            logger.info("Submission Response: {}", response.getBody());

            if (response.getStatusCode() == HttpStatus.OK) {
                logger.info("=== SQL Query submitted successfully! ===");
            } else {
                logger.error("Failed to submit query. Status: {}", response.getStatusCode());
            }

        } catch (Exception e) {
            logger.error("Error submitting final query: {}", e.getMessage(), e);
        }
    }

    private String getSqlQueryForQuestion1() {
        String sqlQuery = "SELECT p.AMOUNT AS SALARY, CONCAT(e.FIRST_NAME, ' ', e.LAST_NAME) AS NAME, " +
                "FLOOR(DATEDIFF(CURDATE(), e.DOB) / 365) AS AGE, d.DEPARTMENT_NAME " +
                "FROM PAYMENTS p " +
                "JOIN EMPLOYEE e ON p.EMP_ID = e.EMP_ID " +
                "JOIN DEPARTMENT d ON e.DEPARTMENT = d.DEPARTMENT_ID " +
                "WHERE DAY(p.PAYMENT_TIME) <> 1 " +
                "AND p.AMOUNT = (SELECT MAX(AMOUNT) FROM PAYMENTS WHERE DAY(PAYMENT_TIME) <> 1);";

        logger.info("Using Question 1 SQL Query (FINAL SOLUTION): {}", sqlQuery);
        return sqlQuery;
    }
}