package com.example.demo.service;

import com.example.demo.dto.WebhookRequest;
import com.example.demo.dto.WebhookResponse;
import com.example.demo.dto.SolutionRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class QualifierService {
    
    private static final Logger logger = LoggerFactory.getLogger(QualifierService.class);
    
    private static final String WEBHOOK_GENERATION_URL = "https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA";
    private static final String SOLUTION_SUBMISSION_URL = "https://bfhldevapigw.healthrx.co.in/hiring/testWebhook/JAVA";
    
    @Autowired
    private RestTemplate restTemplate;
    
    public void executeQualifierFlow() {
        try {
            logger.info("Starting Bajaj Finserv Health Qualifier flow...");
            
            // Step 1: Generate webhook
            WebhookResponse webhookResponse = generateWebhook();
            if (webhookResponse == null) {
                logger.error("Failed to generate webhook. Exiting flow.");
                return;
            }
            
            logger.info("Webhook generated successfully: {}", webhookResponse.getWebhook());
            
            // Step 2: Solve SQL problem based on registration number
            String sqlQuery = solveSqlProblem("REG12347"); // Using the registration number from the request
            if (sqlQuery == null) {
                logger.error("Failed to solve SQL problem. Exiting flow.");
                return;
            }
            
            logger.info("SQL problem solved. Final query: {}", sqlQuery);
            
            // Step 3: Submit solution
            boolean submissionSuccess = submitSolution(webhookResponse.getAccessToken(), sqlQuery);
            if (submissionSuccess) {
                logger.info("Solution submitted successfully!");
            } else {
                logger.error("Failed to submit solution.");
            }
            
        } catch (Exception e) {
            logger.error("Error during qualifier flow execution", e);
        }
    }
    
    private WebhookResponse generateWebhook() {
        try {
            WebhookRequest request = new WebhookRequest("John Doe", "REG12347", "john@example.com");
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            
            HttpEntity<WebhookRequest> entity = new HttpEntity<>(request, headers);
            
            logger.info("Sending webhook generation request to: {}", WEBHOOK_GENERATION_URL);
            ResponseEntity<WebhookResponse> response = restTemplate.postForEntity(
                WEBHOOK_GENERATION_URL, entity, WebhookResponse.class);
            
            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                logger.info("Webhook generated successfully");
                return response.getBody();
            } else {
                logger.error("Failed to generate webhook. Status: {}", response.getStatusCode());
                return null;
            }
            
        } catch (Exception e) {
            logger.error("Error generating webhook", e);
            return null;
        }
    }
    
    private String solveSqlProblem(String regNo) {
        try {
            // Extract last two digits from registration number
            String lastTwoDigits = regNo.substring(regNo.length() - 2);
            int lastTwoDigitsInt = Integer.parseInt(lastTwoDigits);
            
            logger.info("Registration number: {}, Last two digits: {}", regNo, lastTwoDigits);
            
            // Determine question based on last two digits
            if (lastTwoDigitsInt % 2 == 1) {
                // Odd - Question 1
                logger.info("Solving Question 1 (Odd registration number)");
                return solveQuestion1();
            } else {
                // Even - Question 2
                logger.info("Solving Question 2 (Even registration number)");
                return solveQuestion2();
            }
            
        } catch (Exception e) {
            logger.error("Error solving SQL problem", e);
            return null;
        }
    }
    
    private String solveQuestion1() {
        // Question 1 solution - This would be based on the actual question content
        // For now, returning a placeholder query
        logger.info("Solving Question 1 - Placeholder solution");
        return "SELECT * FROM employees WHERE department = 'IT' AND salary > 50000";
    }
    
    private String solveQuestion2() {
        // Question 2 solution - This would be based on the actual question content
        // For now, returning a placeholder query
        logger.info("Solving Question 2 - Placeholder solution");
        return "SELECT department, AVG(salary) as avg_salary FROM employees GROUP BY department HAVING AVG(salary) > 60000";
    }
    
    private boolean submitSolution(String accessToken, String sqlQuery) {
        try {
            SolutionRequest request = new SolutionRequest(sqlQuery);
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("Authorization", accessToken);
            
            HttpEntity<SolutionRequest> entity = new HttpEntity<>(request, headers);
            
            logger.info("Submitting solution to: {}", SOLUTION_SUBMISSION_URL);
            ResponseEntity<String> response = restTemplate.postForEntity(
                SOLUTION_SUBMISSION_URL, entity, String.class);
            
            if (response.getStatusCode() == HttpStatus.OK) {
                logger.info("Solution submitted successfully. Response: {}", response.getBody());
                return true;
            } else {
                logger.error("Failed to submit solution. Status: {}", response.getStatusCode());
                return false;
            }
            
        } catch (Exception e) {
            logger.error("Error submitting solution", e);
            return false;
        }
    }
}
