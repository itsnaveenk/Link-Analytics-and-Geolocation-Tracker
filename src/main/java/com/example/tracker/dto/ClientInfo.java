package com.example.tracker.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ClientInfo {
    private String browser;
    private String operatingSystem;
    private String deviceType;
}
