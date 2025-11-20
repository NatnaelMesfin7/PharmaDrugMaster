package com.example.Pharma.Drug.Master.Dto;

import jakarta.validation.constraints.NotBlank;

public class DrugCategoryDto {

    private Long id;

    @NotBlank(message = "Category name is required")
    private String name;

    private String description;

    // Getters & Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}
