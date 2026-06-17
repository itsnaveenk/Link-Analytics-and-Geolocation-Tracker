package com.example.tracker.service;

import com.example.tracker.dto.AnalyticsResponse;
import com.example.tracker.dto.ClientInfo;
import com.example.tracker.dto.DashboardResponse;
import com.example.tracker.dto.IpGeolocationResponse;
import com.example.tracker.dto.VisitDto;
import com.example.tracker.entity.Link;
import com.example.tracker.entity.Visit;
import com.example.tracker.repository.LinkRepository;
import com.example.tracker.repository.VisitRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Async;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
public class AnalyticsService {

    private final VisitRepository visitRepository;
    private final LinkRepository linkRepository;
    private final IpGeolocationService ipGeolocationService;
    private final UserAgentService userAgentService;

    public AnalyticsService(VisitRepository visitRepository, LinkRepository linkRepository,
                            IpGeolocationService ipGeolocationService, UserAgentService userAgentService) {
        this.visitRepository = visitRepository;
        this.linkRepository = linkRepository;
        this.ipGeolocationService = ipGeolocationService;
        this.userAgentService = userAgentService;
    }

    @Async
    public void recordVisit(Link link, String ipAddress, String userAgentHeader, String referrer) {
        IpGeolocationResponse geo = ipGeolocationService.getGeolocation(ipAddress);
        ClientInfo clientInfo = userAgentService.parseUserAgent(userAgentHeader);

        Visit visit = Visit.builder()
                .link(link)
                .ipAddress(ipAddress)
                .country(geo.getCountry())
                .region(geo.getRegionName())
                .city(geo.getCity())
                .browser(clientInfo.getBrowser())
                .operatingSystem(clientInfo.getOperatingSystem())
                .deviceType(clientInfo.getDeviceType())
                .userAgent(userAgentHeader)
                .referrer(referrer)
                .visitedAt(LocalDateTime.now())
                .build();

        visitRepository.save(visit);
        log.info("Recorded visit for link code: {} from IP: {}", link.getCode(), ipAddress);
    }

    public Page<VisitDto> getVisitHistory(Long linkId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return visitRepository.findByLinkIdOrderByVisitedAtDesc(linkId, pageable)
                .map(v -> VisitDto.builder()
                        .city(v.getCity())
                        .country(v.getCountry())
                        .browser(v.getBrowser())
                        .os(v.getOperatingSystem())
                        .device(v.getDeviceType())
                        .timestamp(v.getVisitedAt())
                        .build());
    }

    public AnalyticsResponse getAnalytics(Long linkId) {
        long totalClicks = visitRepository.countByLinkId(linkId);
        return AnalyticsResponse.builder()
                .totalClicks(totalClicks)
                .countries(visitRepository.findCountryCountsByLinkId(linkId))
                .build();
    }

    public DashboardResponse getDashboardSummary() {
        return DashboardResponse.builder()
                .totalLinks(linkRepository.count())
                .totalClicks(visitRepository.count())
                .topCountries(visitRepository.findTopCountries())
                .topBrowsers(visitRepository.findTopBrowsers())
                .mostVisitedLinks(visitRepository.findMostVisitedLinks())
                .build();
    }
}
