package com.chefonline.dto.recipe;

import com.chefonline.enums.Unit;

import java.math.BigDecimal;
import java.util.List;

public record RecipeResponse(

        Long id, RecipeDraft recipe,

        BigDecimal rewardUsd,

        boolean canCook,

        List<MissingIngredient> missingIngredients

) {

    public record MissingIngredient(
            String name,
            BigDecimal quantity,
            Unit unit
    ) {
    }
}