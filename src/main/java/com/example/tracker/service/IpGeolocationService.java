package com.example.tracker.service;

import com.example.tracker.dto.IpGeolocationResponse;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Service
public class IpGeolocationService {

    private final RestClient restClient;

    public IpGeolocationService() {
        this.restClient = RestClient.create("http://ip-api.com/json");
    }

    public IpGeolocationResponse getGeolocation(String ipAddress) {
        if (ipAddress == null || ipAddress.isBlank() || ipAddress.equals("0:0:0:0:0:0:0:1") || ipAddress.equals("127.0.0.1")) {
            return new IpGeolocationResponse();
        }
        
        try {
            return restClient.get()
                    .uri("/{ip}", ipAddress)
                    .retrieve()
                    .body(IpGeolocationResponse.class);
        } catch (Exception e) {
            // Graceful handling of geolocation API failures
            return new IpGeolocationResponse();
        }
    }
}
