package com.rental.marketplace.entity;

import com.rental.marketplace.enums.RentalStatus;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Entity
@Table(name = "rental_item")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RentalItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Main Info
    @Column(nullable = false)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(nullable = false)
    private String city;

    private String area;
    private String address;

    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(
            name = "rental_item_images",
            joinColumns = @JoinColumn(name = "rental_item_id")
    )
    @Column(name = "image_url")
    private Set<String> imageUrls = new HashSet<>();
    // later can convert to multiple images

    // Owner from User Service
    @Column(nullable = false)
    private Long ownerId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private RentalStatus status = RentalStatus.AVAILABLE;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "category_id", nullable = false)
    private RentalCategory category;


    @OneToMany(mappedBy = "item", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<RentalPricing> pricingOptions = new ArrayList<>();

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @PrePersist
    public void onCreate() {

        // ✅ Extra safety for status
        if (status == null) {
            status = RentalStatus.AVAILABLE;
        }

        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    public void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    // Inside RentalItem.java

    @Column(nullable = false)
    private Double securityDeposit; // ✅ Added for safety

    @Column(nullable = false)
    private String itemCondition; // ✅ e.g., NEW, EXCELLENT, GOOD

    @Column(columnDefinition = "TEXT")
    private String specifications; // ✅ JSON or String for category-specific info (RAM, Size, etc.)

    private String brand; // ✅ Useful for Electronics and Appliances
}
