package com.rental.marketplace.dto.response;

import com.rental.marketplace.enums.RentalDurationType;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RentalPricingResponse {
    private Long id;
    private RentalDurationType durationType;
    private Double price;
    private Integer minDuration;
}
