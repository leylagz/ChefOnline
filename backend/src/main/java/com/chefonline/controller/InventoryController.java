package com.chefonline.controller;

import com.chefonline.dto.ApiResponse;
import com.chefonline.dto.inventory.InventoryRequest;
import com.chefonline.dto.inventory.InventoryResponse;
import com.chefonline.service.InventoryService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/inventory")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
public class InventoryController {

    private final InventoryService inventoryService;
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<InventoryResponse> add(
            Authentication authentication,
            @Valid @RequestBody InventoryRequest request) {

        return ApiResponse.success(
                "Ingredient added successfully",
                inventoryService.add(
                        authentication.getName(), request));
    }

    @GetMapping
    public ApiResponse<List<InventoryResponse>> getAll(
            Authentication authentication) {

        return ApiResponse.success(
                "Inventory retrieved successfully",
                inventoryService.getAll(
                        authentication.getName()));
    }

    @GetMapping("/{id}")
    public ApiResponse<InventoryResponse> getById(
            Authentication authentication,
            @PathVariable Long id) {

        return ApiResponse.success(
                "Ingredient retrieved successfully",
                inventoryService.getById(
                        authentication.getName(), id));
    }

    @PutMapping("/{id}")
    public ApiResponse<InventoryResponse> update(
            Authentication authentication,
            @PathVariable Long id,
            @Valid @RequestBody InventoryRequest request) {

        return ApiResponse.success(
                "Ingredient updated successfully",
                inventoryService.update(
                        authentication.getName(), id, request));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(
            Authentication authentication,
            @PathVariable Long id) {

        inventoryService.delete(
                authentication.getName(), id);

        return ApiResponse.success(
                "Ingredient deleted successfully", null);
    }
}
