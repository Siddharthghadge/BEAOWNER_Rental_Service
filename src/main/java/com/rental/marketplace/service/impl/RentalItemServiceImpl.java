package com.rental.marketplace.service.impl;

import com.rental.marketplace.client.UserServiceClient;
import com.rental.marketplace.dto.request.RentalItemRequest;
import com.rental.marketplace.dto.response.RentalItemResponse;
import com.rental.marketplace.dto.response.RentalPricingResponse;
import com.rental.marketplace.dto.response.UserResponse;
import com.rental.marketplace.entity.RentalCategory;
import com.rental.marketplace.entity.RentalItem;
import com.rental.marketplace.entity.RentalPricing;
import com.rental.marketplace.enums.RentalStatus;
import com.rental.marketplace.exception.ResourceNotFoundException;
import com.rental.marketplace.repository.RentalCategoryRepository;
import com.rental.marketplace.repository.RentalItemRepository;
import com.rental.marketplace.service.CloudinaryUploadService;
import com.rental.marketplace.service.RentalItemService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class RentalItemServiceImpl implements RentalItemService {

    private final RentalItemRepository itemRepo;
    private final RentalCategoryRepository categoryRepo;
    private final UserServiceClient userServiceClient;
    private final CloudinaryUploadService uploadService;

    // ============================
    // CREATE ITEM
    // ============================
    @Override
    @Transactional
    public RentalItemResponse createItem(
            String ownerEmail,
            RentalItemRequest request,
            List<MultipartFile> files
    ) {

        log.info("Creating rental item for owner: {}", ownerEmail);

        UserResponse owner = userServiceClient.getUserByEmail(ownerEmail);

        RentalCategory category = categoryRepo.findById(request.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));

        Set<String> imageUrls = new HashSet<>();

        try {
            if (files != null && !files.isEmpty()) {
                List<String> uploaded = uploadService.uploadMultiple(files, "marketplace/images");
                imageUrls.addAll(uploaded);
            }
        } catch (IOException e) {
            log.error("Image upload failed", e);
            throw new RuntimeException("Image upload failed");
        }

        RentalItem item = RentalItem.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .city(request.getCity())
                .area(request.getArea())
                .address(request.getAddress())
                .imageUrls(imageUrls)
                .ownerId(owner.getId())
                .category(category)
                .securityDeposit(request.getSecurityDeposit())
                .itemCondition(request.getItemCondition())
                .status(RentalStatus.AVAILABLE)
                .build();

        if (request.getPricingOptions() != null && !request.getPricingOptions().isEmpty()) {
            List<RentalPricing> pricingList = request.getPricingOptions().stream()
                    .map(p -> RentalPricing.builder()
                            .durationType(p.getDurationType())
                            .price(p.getPrice())
                            .minDuration(p.getMinDuration())
                            .item(item)
                            .build())
                    .toList();

            item.setPricingOptions(pricingList);
        }

        RentalItem savedItem = itemRepo.save(item);

        return mapToResponse(savedItem, owner);
    }

    // ============================
    // UPDATE ITEM
    // ============================
    @Override
    @Transactional
    public RentalItemResponse updateItem(
            String ownerEmail,
            Long itemId,
            RentalItemRequest request,
            List<MultipartFile> files
    ) {

        log.info("Updating rental item {} for owner {}", itemId, ownerEmail);

        UserResponse owner = userServiceClient.getUserByEmail(ownerEmail);

        RentalItem item = itemRepo.findByIdWithPricing(itemId);
        if (item == null) {
            throw new ResourceNotFoundException("Item not found");
        }

        if (!item.getOwnerId().equals(owner.getId())) {
            throw new RuntimeException("Unauthorized update attempt");
        }

        try {
            if (files != null && !files.isEmpty()) {
                List<String> newUrls = uploadService.uploadMultiple(files, "marketplace/images");
                if (!newUrls.isEmpty()) {
                    item.setImageUrls(new HashSet<>(newUrls));
                }
            }
        } catch (IOException e) {
            log.error("Image upload failed", e);
            throw new RuntimeException("Image upload failed");
        }

        if (request.getStatus() != null) {
            item.setStatus(RentalStatus.valueOf(request.getStatus().toUpperCase()));
        }

        item.setTitle(request.getTitle());
        item.setDescription(request.getDescription());
        item.setArea(request.getArea());
        item.setCity(request.getCity());
        item.setAddress(request.getAddress());
        item.setSecurityDeposit(request.getSecurityDeposit());
        item.setItemCondition(request.getItemCondition());

        if (request.getCategoryId() != null) {
            RentalCategory category = categoryRepo.findById(request.getCategoryId())
                    .orElseThrow(() -> new ResourceNotFoundException("Category not found"));
            item.setCategory(category);
        }

        RentalItem savedItem = itemRepo.save(item);

        return mapToResponse(savedItem, owner);
    }

    // ============================
    // DELETE ITEM
    // ============================
    @Override
    @Transactional
    public void deleteItem(String ownerEmail, Long itemId) {

        UserResponse owner = userServiceClient.getUserByEmail(ownerEmail);

        RentalItem item = itemRepo.findById(itemId)
                .orElseThrow(() -> new ResourceNotFoundException("Item not found"));

        if (!item.getOwnerId().equals(owner.getId())) {
            throw new RuntimeException("Unauthorized delete attempt");
        }

        itemRepo.delete(item);
    }

    // ============================
    // GET SINGLE ITEM
    // ============================
    @Override
    public RentalItemResponse getItem(Long itemId) {

        RentalItem item = itemRepo.findByIdWithPricing(itemId);
        if (item == null) {
            throw new ResourceNotFoundException("Rental item not found with id: " + itemId);
        }

        UserResponse owner = null;
        try {
            owner = userServiceClient.getUserById(item.getOwnerId());
        } catch (Exception e) {
            log.warn("Owner fetch failed for item {}", itemId);
        }

        return mapToResponse(item, owner);
    }

    // ============================
    // GET ALL ITEMS
    // ============================
    @Override
    public List<RentalItemResponse> getAllItems() {

        return itemRepo.findAllWithPricingAndImages()
                .stream()
                .map(item -> {
                    UserResponse owner = null;
                    try {
                        owner = userServiceClient.getUserById(item.getOwnerId());
                    } catch (Exception ignored) {}
                    return mapToResponse(item, owner);
                }).toList();
    }

    // ============================
    // GET ITEMS BY CATEGORY
    // ============================
    @Override
    public List<RentalItemResponse> getItemsByCategory(String categoryName) {

        return itemRepo.findByCategoryWithPricing(categoryName).stream()
                .map(item -> {
                    UserResponse owner = null;
                    try {
                        owner = userServiceClient.getUserById(item.getOwnerId());
                    } catch (Exception ignored) {}
                    return mapToResponse(item, owner);
                }).toList();
    }

    // ============================
    // GET OWNER ITEMS
    // ============================
    @Override
    public List<RentalItemResponse> getOwnerItems(String ownerEmail) {

        UserResponse owner = userServiceClient.getUserByEmail(ownerEmail);

        return itemRepo.findByOwnerIdWithPricing(owner.getId()).stream()
                .map(item -> mapToResponse(item, owner))
                .toList();
    }

    // ============================
    // MAPPER
    // ============================
    private RentalItemResponse mapToResponse(RentalItem item, UserResponse owner) {

        List<RentalPricingResponse> pricingList =
                item.getPricingOptions() == null ? List.of() :
                        item.getPricingOptions().stream()
                                .map(p -> RentalPricingResponse.builder()
                                        .id(p.getId())
                                        .durationType(p.getDurationType())
                                        .price(p.getPrice())
                                        .minDuration(p.getMinDuration())
                                        .build())
                                .toList();

        String primaryImageUrl =
                (item.getImageUrls() != null && !item.getImageUrls().isEmpty())
                        ? item.getImageUrls().stream().findFirst().orElse(null)
                        : null;

        return RentalItemResponse.builder()
                .id(item.getId())
                .title(item.getTitle())
                .description(item.getDescription())
                .city(item.getCity())
                .area(item.getArea())
                .address(item.getAddress())
                .imageUrl(primaryImageUrl)
                .imageUrls(new ArrayList<>(item.getImageUrls()))
                .ownerId(item.getOwnerId())
                .ownerName(owner != null ? owner.getName() : "Verified Owner")
                .ownerPhone(owner != null ? owner.getPhone() : "Contact via Portal")
                .ownerEmail(owner != null ? owner.getEmail() : "Private Email")
                .categoryId(item.getCategory() != null ? item.getCategory().getId() : null)
                .categoryName(item.getCategory() != null ? item.getCategory().getName() : "Uncategorized")
                .status(item.getStatus())
                .securityDeposit(item.getSecurityDeposit())
                .itemCondition(item.getItemCondition())
                .pricingOptions(pricingList)
                .build();
    }
}
