package com.chefonline.controller;

import com.chefonline.dto.ApiResponse;
import com.chefonline.dto.recipe.RecipeResponse;
import com.chefonline.service.RecipeService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import com.chefonline.enums.Language;
import java.util.List;

@RestController
@RequestMapping("/api/recipes")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
public class RecipeController {

    private final RecipeService recipeService;

    @PostMapping("/generate")
    public ApiResponse<RecipeResponse> generate(
            Authentication authentication,
            @RequestParam(defaultValue = "AZ")
            Language language,
            @RequestParam(defaultValue = "2")
            int servings) {

        return ApiResponse.success(
                "Recipe generated successfully",
                recipeService.generate(
                        authentication.getName(),
                        language,
                        servings)
        );
    }

    @GetMapping
    public ApiResponse<List<RecipeResponse>> getAll(
            Authentication authentication,
            @RequestParam(defaultValue = "0") int page) {

        return ApiResponse.success(
                "Recipes retrieved successfully",
                recipeService.getAll(
                        authentication.getName(), page)
        );
    }

    @GetMapping("/{id}")
    public ApiResponse<RecipeResponse> getById(
            Authentication authentication,
            @PathVariable Long id) {

        return ApiResponse.success(
                "Recipe retrieved successfully",
                recipeService.getById(
                        authentication.getName(), id)
        );
    }
}