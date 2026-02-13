package com.rental.marketplace.controller;

import com.rental.marketplace.dto.response.RentalItemResponse;
import com.rental.marketplace.service.RentalItemService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/rentals")
@RequiredArgsConstructor
public class RentalItemController {

    private final RentalItemService rentalItemService;

    // ✅ GET ALL ITEMS
    @GetMapping
    public List<RentalItemResponse> getAllItems() {
        return rentalItemService.getAllItems();
    }

    // ✅ GET BY CATEGORY (Electronics / Furniture etc.)
    @GetMapping("/category/{name}")
    public List<RentalItemResponse> getByCategory(@PathVariable String name) {
        return rentalItemService.getItemsByCategory(name);
    }

    // ✅ GET ITEM BY ID
    @GetMapping("/{id}")
    public RentalItemResponse getItem(@PathVariable Long id) {
        return rentalItemService.getItem(id);
    }
}
