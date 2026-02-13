package com.rental.marketplace.repository;

import com.rental.marketplace.entity.RentalCategory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RentalCategoryRepository extends JpaRepository<RentalCategory, Long> {
    Optional<RentalCategory> findByNameIgnoreCase(String name);
}
