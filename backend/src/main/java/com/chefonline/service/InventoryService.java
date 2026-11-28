package com.chefonline.service;

import com.chefonline.dto.inventory.InventoryRequest;
import com.chefonline.dto.inventory.InventoryResponse;
import com.chefonline.entity.InventoryItem;
import com.chefonline.entity.User;
import com.chefonline.repository.InventoryRepository;
import com.chefonline.repository.UserRepository;
import com.chefonline.util.InventoryUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class InventoryService {

    private final InventoryRepository inventoryRepository;
    private final UserRepository userRepository;

    @Transactional
    public InventoryResponse add(
            String email, InventoryRequest request) {
        userRepository.findByEmailForUpdate(email)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.UNAUTHORIZED,
                                "User not found"));

        User user = findUser(email);

        InventoryItem item = new InventoryItem();

        item.setUser(user);

        applyRequest(item, request);

        InventoryItem saved =
                inventoryRepository.saveAndFlush(item);

        log.info("Inventory item {} added by user {}",
                saved.getId(), user.getId());

        return toResponse(saved);
    }

    public List<InventoryResponse> getAll(String email) {

        User user = findUser(email);

        return inventoryRepository
                .findAllByUserId(user.getId())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public InventoryResponse getById(
            String email, Long id) {

        return toResponse(findItem(email, id));
    }

    @Transactional
    public InventoryResponse update(
            String email, Long id,
            InventoryRequest request) {
        userRepository.findByEmailForUpdate(email)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.UNAUTHORIZED,
                                "User not found"));

        InventoryItem item = findItem(email, id);

        applyRequest(item, request);

        InventoryItem saved =
                inventoryRepository.saveAndFlush(item);

        log.info("Inventory item {} updated", id);

        return toResponse(saved);
    }

    @Transactional
    public void delete(String email, Long id) {
        userRepository.findByEmailForUpdate(email)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.UNAUTHORIZED,
                                "User not found"));

        InventoryItem item = findItem(email, id);

        inventoryRepository.delete(item);

        log.info("Inventory item {} deleted", id);
    }

    private User findUser(String email) {

        return userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.UNAUTHORIZED,
                                "User not found"));
    }

    private InventoryItem findItem(
            String email, Long id) {

        User user = findUser(email);

        return inventoryRepository
                .findByIdAndUserId(id, user.getId())
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Inventory item not found"));
    }

    private void applyRequest(
            InventoryItem item,
            InventoryRequest request) {

        String normalizedName =
                InventoryUtils.normalizeName(
                        request.getName());

        if (normalizedName.isBlank()
                || normalizedName.length() > 100) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid ingredient name");
        }

        item.setName(request.getName().strip());

        item.setNormalizedName(normalizedName);

        item.setQuantity(
                InventoryUtils.normalizeQuantity(
                        request.getQuantity(),
                        request.getUnit()));

        item.setUnit(
                InventoryUtils.normalizeUnit(
                        request.getUnit()));

        item.setExpirationDate(
                request.getExpirationDate());
    }

    private InventoryResponse toResponse(
            InventoryItem item) {

        boolean expired =
                item.getExpirationDate() != null
                        && item.getExpirationDate()
                        .isBefore(LocalDate.now());

        return new InventoryResponse(
                item.getId(),
                item.getName(),
                item.getQuantity(),
                item.getUnit(),
                item.getExpirationDate(),
                expired,
                item.getCreatedAt()
        );
    }
}
