package com.example.tracker.dto;

import lombok.Data;

@Data
public class IpGeolocationResponse {
    private String status;
    private String country;
    private String regionName;
    private String city;
    private String query;
}
