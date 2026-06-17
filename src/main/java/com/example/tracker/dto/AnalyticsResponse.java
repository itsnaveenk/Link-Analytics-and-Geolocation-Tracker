package com.example.tracker.dto;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class AnalyticsResponse {
    private long totalClicks;
    private List<CountryCount> countries;
}
