package com.gradnexa.wear.repository;

import com.gradnexa.wear.entity.DesignTemplate;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DesignTemplateRepository extends JpaRepository<DesignTemplate, Long> {
    List<DesignTemplate> findByActiveTrue();
    List<DesignTemplate> findByCategoryAndActiveTrue(String category);
}