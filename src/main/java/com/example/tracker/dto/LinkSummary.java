package com.example.tracker.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class LinkSummary {
    private String code;
    private String originalUrl;
    private Long clicks;
}
