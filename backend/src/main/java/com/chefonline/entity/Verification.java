package com.chefonline.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;

@Entity
@Table(name = "verifications")
@Getter
@Setter
@NoArgsConstructor
public class Verification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "session_id",
            nullable = false, unique = true)
    private CookingSession session;

    @Column(nullable = false, unique = true, length = 64)
    private String imageHash;

    @Column(nullable = false, length = 50)
    private String imageMimeType;

    @Column(nullable = false, columnDefinition = "bytea")
    private byte[] imageData;

    @Column(nullable = false)
    private boolean aiMatches;

    @Column(nullable = false, length = 2000)
    private String aiReason;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @Column(length = 255)
    private String reviewedBy;

    private Instant reviewedAt;

    @Column(length = 1000)
    private String reviewReason;
}