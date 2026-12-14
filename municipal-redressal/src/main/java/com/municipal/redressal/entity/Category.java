package com.municipal.redressal.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "categories")
@Getter
@Setter
@NoArgsConstructor
public class Category {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Category name is required")
    @Size(min = 3, max = 100, message = "Category name must be 3 to 100 characters")
    @Column(name = "category_name", nullable = false, unique = true)
    private String categoryName;

    @Min(value = 1, message = "SLA hours must be at least 1")
    @Column(name = "default_sla_hours", nullable = false)
    private int defaultSlaHours = 24;

    public Category(String categoryName, int defaultSlaHours) {
        this.categoryName = categoryName;
        this.defaultSlaHours = defaultSlaHours;
    }
}