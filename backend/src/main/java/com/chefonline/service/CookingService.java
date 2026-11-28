package com.chefonline.service;

import com.chefonline.dto.cooking.CookingResponse;
import com.chefonline.dto.recipe.RecipeDraft;
import com.chefonline.entity.CookingSession;
import com.chefonline.entity.InventoryItem;
import com.chefonline.entity.Recipe;
import com.chefonline.entity.User;
import com.chefonline.enums.CookingStatus;
import com.chefonline.enums.Unit;
import com.chefonline.repository.CookingRepository;
import com.chefonline.repository.InventoryRepository;
import com.chefonline.repository.RecipeRepository;
import com.chefonline.repository.UserRepository;
import com.chefonline.util.InventoryUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.data.domain.PageRequest;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class CookingService {

    private final CookingRepository cookingRepository;
    private final RecipeRepository recipeRepository;
    private final InventoryRepository inventoryRepository;
    private final UserRepository userRepository;

    @Transactional
    public CookingResponse start(
            String email, Long recipeId) {

        User user = userRepository
                .findByEmailForUpdate(email)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.UNAUTHORIZED,
                                "User not found"));

        Recipe recipe = recipeRepository
                .findByIdAndUser_Email(recipeId, email)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Recipe not found"));

        var existing = cookingRepository
                .findByRecipe_Id(recipeId);

        if (existing.isPresent()) {
            return toResponse(existing.get());
        }

        LocalDate today = LocalDate.now();

        List<InventoryItem> inventory =
                inventoryRepository
                        .findAllByUserId(user.getId())
                        .stream()
                        .filter(item ->
                                item.getExpirationDate() == null
                                        || !item.getExpirationDate()
                                        .isBefore(today))
                        .sorted(Comparator.comparing(
                                        InventoryItem::getExpirationDate,
                                        Comparator.nullsLast(
                                                Comparator.naturalOrder()))
                                .thenComparing(
                                        InventoryItem::getId))
                        .toList();

        for (RecipeDraft.Ingredient ingredient :
                recipe.getRecipeData().ingredients()) {

            String name = InventoryUtils.normalizeName(
                    ingredient.name());

            Unit unit = InventoryUtils.normalizeUnit(
                    ingredient.unit());

            BigDecimal remaining =
                    InventoryUtils.normalizeQuantity(
                            ingredient.quantity(),
                            ingredient.unit());

            for (InventoryItem item : inventory) {

                if (!item.getNormalizedName().equals(name)
                        || item.getUnit() != unit) {
                    continue;
                }

                BigDecimal used =
                        item.getQuantity().min(remaining);

                item.setQuantity(
                        item.getQuantity().subtract(used));

                remaining = remaining.subtract(used);

                if (remaining.signum() == 0) {
                    break;
                }
            }

            if (remaining.signum() > 0) {

                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Insufficient ingredient: "
                                + ingredient.name());
            }
        }

        for (InventoryItem item : inventory) {

            if (item.getQuantity().signum() == 0) {
                inventoryRepository.delete(item);
            }
        }

        CookingSession session = new CookingSession();

        session.setRecipe(recipe);
        session.setStatus(CookingStatus.STARTED);

        CookingSession saved =
                cookingRepository.saveAndFlush(session);

        log.info("Cooking session {} started",
                saved.getId());

        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<CookingResponse> getAll(
            String email, int page) {

        if (page < 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Page must not be negative");
        }

        return cookingRepository
                .findByRecipe_User_EmailOrderByIdDesc(
                        email,
                        PageRequest.of(page, 20))
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public CookingResponse getById(
            String email, Long id) {

        CookingSession session = cookingRepository
                .findByIdAndRecipe_User_Email(id, email)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Cooking session not found"));

        return toResponse(session);
    }

    private CookingResponse toResponse(
            CookingSession session) {
        return new CookingResponse(
                session.getId(),
                session.getRecipe().getId(),
                session.getRecipe().getRecipeData().title(),
                session.getStatus(),
                session.getRecipe().getRewardUsd(),
                session.getStartedAt()
        );
    }
}
