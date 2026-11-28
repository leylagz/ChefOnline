package com.chefonline.dto.recipe;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;

public record NutritionDraft(

        @NotNull
        @Min(1)
        Integer servings,

        @NotNull
        @PositiveOrZero
        BigDecimal caloriesKcal,

        @NotNull
        @PositiveOrZero
        BigDecimal proteinGrams,

        @NotNull
        @PositiveOrZero
        BigDecimal carbohydrateGrams,

        @NotNull
        @PositiveOrZero
        BigDecimal fatGrams

) {
}
