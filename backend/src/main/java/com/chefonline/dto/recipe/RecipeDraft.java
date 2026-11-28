package com.chefonline.dto.recipe;

import com.chefonline.enums.Difficulty;
import com.chefonline.enums.Unit;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.util.List;

public record RecipeDraft(

        @NotBlank
        @Size(max = 200)
        String title,

        @NotBlank
        @Size(max = 2000)
        String description,

        @NotNull
        @Min(1)
        @Max(600)
        Integer cookingTimeMinutes,

        @NotNull
        Difficulty difficulty,

        @NotEmpty
        @Size(max = 30)
        List<@NotNull @Valid Ingredient> ingredients,

        @NotEmpty
        @Size(max = 30)
        List<@NotBlank @Size(max = 1000) String> steps,

        @Valid
        NutritionDraft nutrition

) {

        public record Ingredient(

                @NotBlank
                @Size(max = 100)
                String name,

                @NotNull
                @Positive
                @Digits(integer = 10, fraction = 6)
                BigDecimal quantity,

                @NotNull
                Unit unit
        ) {
        }
}