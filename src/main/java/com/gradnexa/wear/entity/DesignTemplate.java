package com.gradnexa.wear.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

/**
 * A pre-made design template uploaded by admin.
 * Users browse these on the product/checkout page and pick one to print.
 */
@Entity
@Table(name = "design_templates")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DesignTemplate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    private String description;

    /** Cloudinary URL of the design image */
    @Column(nullable = false)
    private String imageUrl;

    /** e.g. "Anime", "Coding", "Motivational", "Streetwear" */
    private String category;

    @Builder.Default
    private boolean active = true;

    @CreationTimestamp
    private LocalDateTime createdAt;
}