package com.urlshortener.repository;

import com.urlshortener.model.Click;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ClickRepository extends JpaRepository<Click, Long> {
    List<Click> findByUrlIdOrderByCreatedAtDesc(Long urlId);
    
    @Query("SELECT c FROM Click c WHERE c.url.id = :urlId AND c.createdAt >= :since")
    List<Click> findRecentClicksByUrlId(@Param("urlId") Long urlId, @Param("since") LocalDateTime since);
    
    long countByUrlId(Long urlId);
}
