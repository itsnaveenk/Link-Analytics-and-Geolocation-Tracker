package com.example.tracker.controller;

import com.example.tracker.dto.AnalyticsResponse;
import com.example.tracker.dto.LinkRequest;
import com.example.tracker.dto.LinkResponse;
import com.example.tracker.dto.VisitDto;
import com.example.tracker.entity.Link;
import com.example.tracker.service.AnalyticsService;
import com.example.tracker.service.LinkService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.util.List;

@RestController
@RequestMapping("/api/links")
public class LinkController {

    private final LinkService linkService;
    private final AnalyticsService analyticsService;

    public LinkController(LinkService linkService, AnalyticsService analyticsService) {
        this.linkService = linkService;
        this.analyticsService = analyticsService;
    }

    @GetMapping
    public ResponseEntity<List<Link>> getAllLinks() {
        return ResponseEntity.ok(linkService.getAllLinks());
    }

    @PostMapping
    public ResponseEntity<LinkResponse> createLink(@RequestBody LinkRequest request, HttpServletRequest httpRequest) {
        Link link = linkService.createLink(request.getUrl());

        String baseUrl = ServletUriComponentsBuilder.fromRequestUri(httpRequest)
                .replacePath(null)
                .build()
                .toUriString();

        String trackingUrl = baseUrl + "/l/" + link.getCode();

        LinkResponse response = LinkResponse.builder()
                .id(link.getId())
                .code(link.getCode())
                .trackingUrl(trackingUrl)
                .build();

        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Link> getLink(@PathVariable Long id) {
        return ResponseEntity.ok(linkService.getLinkById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Link> updateLink(@PathVariable Long id, @RequestBody LinkRequest request) {
        return ResponseEntity.ok(linkService.updateLink(id, request.getUrl()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteLink(@PathVariable Long id) {
        linkService.deleteLink(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/visits")
    public ResponseEntity<Page<VisitDto>> getVisitHistory(
            @PathVariable Long id,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(analyticsService.getVisitHistory(id, page, size));
    }

    @GetMapping("/{id}/analytics")
    public ResponseEntity<AnalyticsResponse> getAnalytics(@PathVariable Long id) {
        return ResponseEntity.ok(analyticsService.getAnalytics(id));
    }
}
