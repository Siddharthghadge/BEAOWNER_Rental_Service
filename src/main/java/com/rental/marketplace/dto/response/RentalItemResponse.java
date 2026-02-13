package com.rental.marketplace.dto.response;

import com.rental.marketplace.enums.RentalStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RentalItemResponse {
    private Long id;
    private String title;
    private String description;
    private String city;
    private String area;
    private String address;

    // ✅ Keep this for single-image compatibility
    private String imageUrl;

    // ✅ ADD THIS for the 3-image gallery support
    private List<String> imageUrls;

    private Long ownerId;
    private String ownerName;
    private String ownerPhone;
    private String ownerEmail;
    private Long categoryId;
    private String categoryName;
    private RentalStatus status;
    private Double securityDeposit;
    private String itemCondition;
    private List<RentalPricingResponse> pricingOptions;
}