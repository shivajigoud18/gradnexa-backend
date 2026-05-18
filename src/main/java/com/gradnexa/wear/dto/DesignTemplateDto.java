package com.gradnexa.wear.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class DesignTemplateDto {
    private Long id;
    private String name;
    private String description;
    private String imageUrl;
    private String category;
    private boolean active;
    private LocalDateTime createdAt;
}