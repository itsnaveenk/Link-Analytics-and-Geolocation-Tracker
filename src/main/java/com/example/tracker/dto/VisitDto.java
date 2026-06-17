package com.example.tracker.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class VisitDto {
    private String city;
    private String country;
    private String browser;
    private String os;
    private String device;
    private LocalDateTime timestamp;
}
