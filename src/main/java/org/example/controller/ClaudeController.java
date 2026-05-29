package org.example.controller;

import jakarta.validation.Valid;
import org.example.dto.ClaudeRequest;
import org.example.dto.ClaudeResponse;
import org.example.service.ClaudeService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/claude-code")
public class ClaudeController {

    private final ClaudeService claudeService;

    public ClaudeController(ClaudeService claudeService) {
        this.claudeService = claudeService;
    }

    @PostMapping("/execute")
    public ResponseEntity<ClaudeResponse> execute(@Valid @RequestBody ClaudeRequest request) {
        ClaudeResponse response = claudeService.execute(request);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/health")
    public ResponseEntity<ClaudeResponse> healthCheck() {
        ClaudeResponse response = claudeService.healthCheck();
        return ResponseEntity.ok(response);
    }
}