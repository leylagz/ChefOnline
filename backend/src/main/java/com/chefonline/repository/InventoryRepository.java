package com.chefonline.repository;

import com.chefonline.entity.InventoryItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface InventoryRepository
        extends JpaRepository<InventoryItem, Long> {

    List<InventoryItem> findAllByUserId(Long userId);

    Optional<InventoryItem> findByIdAndUserId(
            Long id, Long userId);

    List<InventoryItem> findAllByUserIdAndNormalizedName(
            Long userId, String normalizedName);
}
