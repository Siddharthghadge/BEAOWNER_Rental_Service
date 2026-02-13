package com.rental.marketplace.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "rental_category", uniqueConstraints = @UniqueConstraint(columnNames = "name"))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RentalCategory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name; // ELECTRONICS, FURNITURE, etc.
}
