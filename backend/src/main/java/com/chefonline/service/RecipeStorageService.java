package com.chefonline.service;

import com.chefonline.dto.recipe.RecipeDraft;
import com.chefonline.entity.Recipe;
import com.chefonline.entity.User;
import com.chefonline.repository.RecipeRepository;
import com.chefonline.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class RecipeStorageService {

    private final RecipeRepository recipeRepository;
    private final UserRepository userRepository;

    @Transactional
    public Recipe save(String email, RecipeDraft draft) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.UNAUTHORIZED,
                                "User not found"));

        Recipe recipe = new Recipe();

        recipe.setUser(user);
        recipe.setRecipeData(draft);
        recipe.setRewardUsd(
                draft.difficulty().getReward());

        return recipeRepository.saveAndFlush(recipe);
    }

    @Transactional(readOnly = true)
    public List<Recipe> getAll(String email, int page) {

        return recipeRepository
                .findByUser_EmailOrderByIdDesc(
                        email,
                        PageRequest.of(page, 20));
    }

    @Transactional(readOnly = true)
    public Recipe getById(String email, Long id) {

        return recipeRepository
                .findByIdAndUser_Email(id, email)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Recipe not found"));
    }
}