package com.example.tracker.service;

import com.example.tracker.entity.Link;
import com.example.tracker.repository.LinkRepository;
import com.example.tracker.repository.VisitRepository;
import org.apache.commons.lang3.RandomStringUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
public class LinkService {

    private final LinkRepository linkRepository;
    private final VisitRepository visitRepository;

    public LinkService(LinkRepository linkRepository, VisitRepository visitRepository) {
        this.linkRepository = linkRepository;
        this.visitRepository = visitRepository;
    }

    public List<Link> getAllLinks() {
        return linkRepository.findAll();
    }

    public Link createLink(String originalUrl) {
        String code;
        do {
            code = RandomStringUtils.randomAlphanumeric(6);
        } while (linkRepository.findByCode(code).isPresent());

        Link link = Link.builder()
                .code(code)
                .originalUrl(originalUrl)
                .createdAt(LocalDateTime.now())
                .build();

        log.info("Created new tracking link with code: {}", code);
        return linkRepository.save(link);
    }

    public Link getLinkByCode(String code) {
        return linkRepository.findByCode(code)
                .orElseThrow(() -> {
                    log.error("Link not found for code: {}", code);
                    return new RuntimeException("Link not found");
                });
    }

    public Link getLinkById(Long id) {
        return linkRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Link not found for id: {}", id);
                    return new RuntimeException("Link not found");
                });
    }

    public Link updateLink(Long id, String newOriginalUrl) {
        Link link = getLinkById(id);
        link.setOriginalUrl(newOriginalUrl);
        log.info("Updated original URL for link id {}: {}", id, newOriginalUrl);
        return linkRepository.save(link);
    }

    @Transactional
    public void deleteLink(Long id) {
        Link link = getLinkById(id);
        visitRepository.deleteByLinkId(link.getId());
        linkRepository.delete(link);
        log.info("Deleted link and associated analytics for id: {}", id);
    }
}
