package org.example.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ClaudeResponse {

    private boolean success;
    private String result;
    private String error;
    private Integer exitCode;
    private String timestamp;
}