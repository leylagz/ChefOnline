package com.chefonline.repository;

import com.chefonline.entity.Recipe;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Pageable;

import java.util.Optional;
import java.util.List;

public interface RecipeRepository extends JpaRepository<Recipe, Long> {
    List<Recipe> findByUser_EmailOrderByIdDesc(
            String email, Pageable pageable);

    Optional<Recipe> findByIdAndUser_Email(
            Long id, String email);
}