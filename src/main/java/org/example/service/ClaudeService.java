package org.example.service;

import org.example.dto.ClaudeRequest;
import org.example.dto.ClaudeResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@Service
public class ClaudeService {

    private static final Logger log = LoggerFactory.getLogger(ClaudeService.class);

    private final RestTemplate restTemplate;
    private final String claudeApiUrl;

    public ClaudeService(RestTemplate restTemplate, @Qualifier("claudeApiUrl") String claudeApiUrl) {
        this.restTemplate = restTemplate;
        this.claudeApiUrl = claudeApiUrl;
    }

    public ClaudeResponse execute(ClaudeRequest request) {
        String endpoint = claudeApiUrl + "/api/claude";
        log.info("调用Claude API: {}", request.getPrompt());

        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            Map<String, String> requestBody = new HashMap<>();
            requestBody.put("prompt", request.getPrompt());

            HttpEntity<Map<String, String>> entity = new HttpEntity<>(requestBody, headers);

            ResponseEntity<Map> response = restTemplate.exchange(
                    endpoint,
                    HttpMethod.POST,
                    entity,
                    Map.class
            );

            Map<String, Object> body = response.getBody();

            if (body != null && Boolean.TRUE.equals(body.get("success"))) {
                String result = (String) body.get("result");
                String timestamp = (String) body.get("timestamp");
                return ClaudeResponse.builder()
                        .success(true)
                        .result(result)
                        .timestamp(timestamp)
                        .build();
            } else {
                return ClaudeResponse.builder()
                        .success(false)
                        .error(body != null ? body.get("error").toString() : "未知错误")
                        .timestamp(String.valueOf(System.currentTimeMillis()))
                        .build();
            }

        } catch (Exception e) {
            log.error("调用Claude API失败", e);
            return ClaudeResponse.builder()
                    .success(false)
                    .error("调用失败: " + e.getMessage())
                    .timestamp(String.valueOf(System.currentTimeMillis()))
                    .build();
        }
    }

    public ClaudeResponse healthCheck() {
        String endpoint = claudeApiUrl + "/health";

        try {
            ResponseEntity<Map> response = restTemplate.getForEntity(endpoint, Map.class);
            Map<String, Object> body = response.getBody();

            return ClaudeResponse.builder()
                    .success(response.getStatusCode().is2xxSuccessful())
                    .result(body != null ? body.toString() : "健康检查通过")
                    .timestamp(String.valueOf(System.currentTimeMillis()))
                    .build();

        } catch (Exception e) {
            log.error("健康检查失败", e);
            return ClaudeResponse.builder()
                    .success(false)
                    .error("健康检查失败: " + e.getMessage())
                    .timestamp(String.valueOf(System.currentTimeMillis()))
                    .build();
        }
    }
}