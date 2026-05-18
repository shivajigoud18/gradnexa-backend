package com.gradnexa.wear.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "addresses")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Address {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    private String fullName;
    private String phone;
    private String addressLine1;
    private String addressLine2;
    private String city;
    private String state;
    private String postalCode;

    // FIX: @Builder.Default required — without it, builder().build()
    //      sets country = null instead of "India"
    @Builder.Default
    private String country = "India";

    // FIX: @Builder.Default required — without it, builder().build()
    //      sets isDefault = false (primitives default to 0/false anyway,
    //      but the warning is still raised and consistency matters)
    @Builder.Default
    private boolean isDefault = false;
}