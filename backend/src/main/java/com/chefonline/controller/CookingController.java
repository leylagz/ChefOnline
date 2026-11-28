package com.chefonline.controller;

import com.chefonline.dto.ApiResponse;
import com.chefonline.dto.cooking.CookingResponse;
import com.chefonline.service.CookingService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/cooking")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
public class CookingController {

    private final CookingService cookingService;

    @PostMapping("/start/{recipeId}")
    public ApiResponse<CookingResponse> start(
            Authentication authentication,
            @PathVariable Long recipeId) {

        return ApiResponse.success(
                "Cooking session started",
                cookingService.start(
                        authentication.getName(),
                        recipeId)
        );
    }

    @GetMapping
    public ApiResponse<List<CookingResponse>> getAll(
            Authentication authentication,
            @RequestParam(defaultValue = "0") int page) {

        return ApiResponse.success(
                "Cooking sessions retrieved",
                cookingService.getAll(
                        authentication.getName(), page)
        );
    }

    @GetMapping("/{id}")
    public ApiResponse<CookingResponse> getById(
            Authentication authentication,
            @PathVariable Long id) {

        return ApiResponse.success(
                "Cooking session retrieved",
                cookingService.getById(
                        authentication.getName(), id)
        );
    }
}