package com.rental.marketplace.controller;

import com.rental.marketplace.dto.response.RentalItemResponse;
import com.rental.marketplace.entity.RentalCategory;
import com.rental.marketplace.repository.RentalCategoryRepository;
import com.rental.marketplace.service.RentalItemService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
@RequiredArgsConstructor
@Slf4j
//@CrossOrigin(origins = "*") // Allows your React frontend to connect without CORS issues
public class RentalCategoryController {

    private final RentalCategoryRepository repo;
    private final RentalItemService rentalItemService;

    // ✅ Used to populate the Category Grid on the Homepage
    @GetMapping
    public ResponseEntity<List<RentalCategory>> getAll() {
        return ResponseEntity.ok(repo.findAll());
    }

    // ✅ Protected: Only Admins should be able to create new categories manually
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<RentalCategory> create(@RequestBody RentalCategory category) {
        log.info("Admin creating new category: {}", category.getName());
        return ResponseEntity.ok(repo.save(category));
    }

    // ✅ Used when a user clicks a Category Card (e.g., /api/categories/category/Electronics)
    @GetMapping("/category/{name}")
    public ResponseEntity<List<RentalItemResponse>> getByCategory(@PathVariable String name) {
        log.info("Fetching items for category: {}", name);
        List<RentalItemResponse> items = rentalItemService.getItemsByCategory(name);
        return ResponseEntity.ok(items);
    }

    // ✅ New: Specific endpoint for the "All" section
    @GetMapping("/category/all")
    public ResponseEntity<List<RentalItemResponse>> getAllItems() {
        return ResponseEntity.ok(rentalItemService.getAllItems());
    }
}