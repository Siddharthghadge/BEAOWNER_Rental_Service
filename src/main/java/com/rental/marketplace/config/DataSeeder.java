package com.rental.marketplace.config;

import com.rental.marketplace.entity.RentalCategory;
import com.rental.marketplace.repository.RentalCategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Configuration;

import java.util.Arrays;
import java.util.List;

@Configuration
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final RentalCategoryRepository categoryRepo;

    @Override
    public void run(String... args) {
        if (categoryRepo.count() == 0) {
            List<String> categories = Arrays.asList(
                    "Vehicles","Home Appliances", "Electronics",
                    "Furniture", "Medical Equipment", "Musical Instruments",
                    "Kids Toys", "Sports", "Properties","Gym Equipments",
                     "Machines & Tools", "Camera & Lenses",
                     "Drones", "Clothes", "Biking & Hiking Gear"
            );

            categories.forEach(name -> {
                categoryRepo.save(RentalCategory.builder().name(name).build());
            });

            System.out.println("✅ " + categories.size() + " categories seeded successfully!");
        }
    }
}