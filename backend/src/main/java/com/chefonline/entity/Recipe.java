package com.chefonline.entity;

import com.chefonline.dto.recipe.RecipeDraft;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "recipes")
@Getter
@Setter
@NoArgsConstructor
public class Recipe {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "recipe_data",
            columnDefinition = "jsonb",
            nullable = false,
            updatable = false)
    private RecipeDraft recipeData;

    @Column(nullable = false, precision = 10,
            scale = 2, updatable = false)
    private BigDecimal rewardUsd;

    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private Instant createdAt;
}
