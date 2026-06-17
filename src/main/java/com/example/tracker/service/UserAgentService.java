package com.example.tracker.service;

import com.example.tracker.dto.ClientInfo;
import org.springframework.stereotype.Service;
import ua_parser.Client;
import ua_parser.Parser;

@Service
public class UserAgentService {

    private final Parser parser;

    public UserAgentService() {
        this.parser = new Parser();
    }

    public ClientInfo parseUserAgent(String userAgentString) {
        if (userAgentString == null || userAgentString.isBlank()) {
            return ClientInfo.builder()
                    .browser("Unknown")
                    .operatingSystem("Unknown")
                    .deviceType("Unknown")
                    .build();
        }

        Client client = parser.parse(userAgentString);

        String browser = client.userAgent != null ? client.userAgent.family : "Unknown";
        String os = client.os != null ? client.os.family : "Unknown";
        String device = client.device != null ? client.device.family : "Unknown";

        return ClientInfo.builder()
                .browser(browser)
                .operatingSystem(os)
                .deviceType(device)
                .build();
    }
}
