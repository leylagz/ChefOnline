package com.chefonline.entity;

import com.chefonline.enums.CookingStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;

@Entity
@Table(name = "cooking_sessions")
@Getter
@Setter
@NoArgsConstructor
public class CookingSession {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "recipe_id",
            nullable = false, unique = true)
    private Recipe recipe;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private CookingStatus status = CookingStatus.STARTED;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private Instant startedAt;
}