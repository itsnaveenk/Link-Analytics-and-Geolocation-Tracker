package com.example.tracker.repository;

import com.example.tracker.dto.BrowserCount;
import com.example.tracker.dto.CountryCount;
import com.example.tracker.dto.LinkSummary;
import com.example.tracker.entity.Visit;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface VisitRepository extends JpaRepository<Visit, Long> {
    
    Page<Visit> findByLinkIdOrderByVisitedAtDesc(Long linkId, Pageable pageable);

    void deleteByLinkId(Long linkId);

    @Query("SELECT COUNT(v) FROM Visit v WHERE v.link.id = :linkId")
    long countByLinkId(@Param("linkId") Long linkId);

    @Query("SELECT new com.example.tracker.dto.CountryCount(v.country, COUNT(v)) FROM Visit v WHERE v.link.id = :linkId GROUP BY v.country ORDER BY COUNT(v) DESC")
    List<CountryCount> findCountryCountsByLinkId(@Param("linkId") Long linkId);

    @Query("SELECT new com.example.tracker.dto.CountryCount(v.country, COUNT(v)) FROM Visit v GROUP BY v.country ORDER BY COUNT(v) DESC")
    List<CountryCount> findTopCountries();

    @Query("SELECT new com.example.tracker.dto.BrowserCount(v.browser, COUNT(v)) FROM Visit v GROUP BY v.browser ORDER BY COUNT(v) DESC")
    List<BrowserCount> findTopBrowsers();

    @Query("SELECT new com.example.tracker.dto.LinkSummary(v.link.code, v.link.originalUrl, COUNT(v)) FROM Visit v GROUP BY v.link.code, v.link.originalUrl ORDER BY COUNT(v) DESC")
    List<LinkSummary> findMostVisitedLinks();
}
