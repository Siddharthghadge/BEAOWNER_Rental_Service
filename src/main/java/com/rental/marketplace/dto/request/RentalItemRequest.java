package com.rental.marketplace.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RentalItemRequest {

    @NotBlank
    private String title;

    private String description;

    @NotBlank
    private String city;

    private String area;
    private String address;

    private String imageUrl;

    @NotNull
    private Long categoryId;

    @Valid
    @NotNull
    private List<RentalPricingRequest> pricingOptions;

    // RentalItemRequest.java should include these:
    private Double securityDeposit;
    private String itemCondition;
    private String status;
// ... plus other fields
}
