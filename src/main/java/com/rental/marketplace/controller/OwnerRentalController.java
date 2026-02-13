package com.rental.marketplace.controller;

import com.rental.marketplace.dto.request.RentalItemRequest;
import com.rental.marketplace.dto.response.RentalItemResponse;
import com.rental.marketplace.service.RentalItemService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/owner/rentals")
@RequiredArgsConstructor
public class OwnerRentalController {

    private final RentalItemService rentalItemService;




    @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public RentalItemResponse update(
            @PathVariable Long id,
            @RequestPart("data") String requestJson,
            // ✅ Changed from MultipartFile to List<MultipartFile>
            @RequestPart(value = "file", required = false) List<MultipartFile> files,
            Authentication authentication) throws Exception {

        // 1. Parse JSON manually (as per your existing logic)
        ObjectMapper mapper = new ObjectMapper();
        // Ensure this handles the new 'status' field added to your DTO
        RentalItemRequest request = mapper.readValue(requestJson, RentalItemRequest.class);

        String ownerEmail = authentication.getName();

        // 2. Pass the list of files to the service
        // This matches your service: updateItem(String, Long, RentalItemRequest, List<MultipartFile>)
        return rentalItemService.updateItem(ownerEmail, id, request, files);
    }

    @DeleteMapping("/{id}")
    public String delete(@PathVariable Long id, Authentication authentication) {

        String ownerEmail = (String) authentication.getPrincipal();
        rentalItemService.deleteItem(ownerEmail, id);
        return "Rental item deleted successfully";
    }

    @GetMapping("/my-items")
    public List<RentalItemResponse> myItems(Authentication authentication) {
        if (authentication == null) {
            throw new RuntimeException("Not authenticated");
        }
        // Use getName() instead of casting getPrincipal()
        String ownerEmail = authentication.getName();
        return rentalItemService.getOwnerItems(ownerEmail);
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public RentalItemResponse create(
            @RequestPart("data") String requestJson,
            @RequestPart("file") List<MultipartFile> files,
            Authentication authentication) throws Exception {

        ObjectMapper mapper = new ObjectMapper();
        RentalItemRequest request = mapper.readValue(requestJson, RentalItemRequest.class);

        return rentalItemService.createItem(
                authentication.getName(),
                request,
                files
        );
    }



}
