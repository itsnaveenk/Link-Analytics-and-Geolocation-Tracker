package com.example.tracker.dto;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class DashboardResponse {
    private long totalLinks;
    private long totalClicks;
    private List<CountryCount> topCountries;
    private List<BrowserCount> topBrowsers;
    private List<LinkSummary> mostVisitedLinks;
}
