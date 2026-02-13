package com.rental.marketplace.repository;

import com.rental.marketplace.entity.RentalItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface RentalItemRepository extends JpaRepository<RentalItem, Long> {

    // ✅ Fetch Owner Items WITH pricing + images
    @Query("""
        SELECT DISTINCT r
        FROM RentalItem r
        LEFT JOIN FETCH r.pricingOptions
        LEFT JOIN FETCH r.imageUrls
        WHERE r.ownerId = :ownerId
    """)
    List<RentalItem> findByOwnerIdWithPricing(@Param("ownerId") Long ownerId);


    // ✅ Fetch Single Item WITH pricing + images
    @Query("""
        SELECT DISTINCT r
        FROM RentalItem r
        LEFT JOIN FETCH r.pricingOptions
        LEFT JOIN FETCH r.imageUrls
        WHERE r.id = :itemId
    """)
    RentalItem findByIdWithPricing(@Param("itemId") Long itemId);


    // ✅ Fetch Category Items WITH pricing + images
    @Query("""
       SELECT DISTINCT r
       FROM RentalItem r
       LEFT JOIN FETCH r.pricingOptions
       LEFT JOIN FETCH r.imageUrls
       WHERE LOWER(r.category.name) = LOWER(:name)
    """)
    List<RentalItem> findByCategoryWithPricing(@Param("name") String name);


    // ✅ Fetch ALL Items WITH pricing + images
    @Query("""
       SELECT DISTINCT r
       FROM RentalItem r
       LEFT JOIN FETCH r.pricingOptions
       LEFT JOIN FETCH r.imageUrls
    """)
    List<RentalItem> findAllWithPricingAndImages();
}
