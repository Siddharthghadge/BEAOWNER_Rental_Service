package com.rental.marketplace.dto.request;

import com.rental.marketplace.enums.RentalDurationType;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RentalPricingRequest {

    @NotNull
    private RentalDurationType durationType;

    @NotNull
    @Min(1)
    private Double price;

    @NotNull
    @Min(1)
    private Integer minDuration;
}
