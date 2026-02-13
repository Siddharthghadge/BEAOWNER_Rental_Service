package com.rental.marketplace.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.rental.marketplace.enums.RentalDurationType;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "rental_pricing")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RentalPricing {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RentalDurationType durationType; // DAILY, WEEKLY, MONTHLY

    @Column(nullable = false)
    private Double price;

    @Column(nullable = false)
    private Integer minDuration; // minimum days/months

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "item_id", nullable = false)
    @JsonIgnore
    private RentalItem item;
}
