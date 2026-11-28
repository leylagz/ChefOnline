package com.chefonline.repository;

import com.chefonline.entity.CookingSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Pageable;

import java.util.Optional;
import java.util.List;

public interface CookingRepository
        extends JpaRepository<CookingSession, Long> {

    Optional<CookingSession> findByRecipe_Id(
            Long recipeId);

    Optional<CookingSession> findByIdAndRecipe_User_Email(
            Long id, String email);

    List<CookingSession>
    findByRecipe_User_EmailOrderByIdDesc(
            String email, Pageable pageable);
}