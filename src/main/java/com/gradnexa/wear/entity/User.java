package com.gradnexa.wear.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String password;

    @Column(nullable = false)
    private String firstName;

    @Column(nullable = false)
    private String lastName;

    private String phone;

    private String profileImage;

    // FIX: @Builder.Default — without it builder().build() sets role = null
    //      instead of Role.ROLE_USER, causing NullPointerException at runtime
    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role = Role.ROLE_USER;

    // FIX: @Builder.Default — without it builder().build() sets enabled = false
    //      locking every newly registered user out immediately
    @Builder.Default
    private boolean enabled = true;

    // FIX: @Builder.Default — without it builder().build() sets blocked = true
    //      (actually false for primitives, but Lombok still warns and the
    //       explicit intent should be preserved)
    @Builder.Default
    private boolean blocked = false;

    // Already has @Builder.Default — no change needed
    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<Address> addresses = new ArrayList<>();

    @CreationTimestamp
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;
}