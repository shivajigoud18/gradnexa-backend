package com.gradnexa.wear.repository;

import com.gradnexa.wear.entity.SearchLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
public interface SearchLogRepository extends JpaRepository<SearchLog, Long> {

    @Query("SELECT s.query FROM SearchLog s ORDER BY s.count DESC LIMIT :limit")
    List<String> findTopSearches(int limit);

    @Modifying
    @Transactional
    @Query(value = """
        INSERT INTO search_logs (query, count)
        VALUES (:query, 1)
        ON DUPLICATE KEY UPDATE count = count + 1
        """, nativeQuery = true)
    void incrementOrInsert(String query);
}