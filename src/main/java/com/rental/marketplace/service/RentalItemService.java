package com.rental.marketplace.service;

import com.rental.marketplace.dto.request.RentalItemRequest;
import com.rental.marketplace.dto.response.RentalItemResponse;
import org.springframework.web.multipart.MultipartFile; // ✅ Add this import
import java.util.List;

public interface RentalItemService {

    // ✅ Change this line to accept the MultipartFile
    RentalItemResponse createItem(
            String ownerEmail,
            RentalItemRequest request,
            List<MultipartFile> files
    );
    // Inside RentalItemService.java
    RentalItemResponse updateItem(String ownerEmail, Long itemId, RentalItemRequest request, List<MultipartFile> files);
    void deleteItem(String ownerEmail, Long itemId);

    RentalItemResponse getItem(Long itemId);

    List<RentalItemResponse> getAllItems();

    List<RentalItemResponse> getOwnerItems(String ownerEmail);

    List<RentalItemResponse> getItemsByCategory(String categoryName);
}