package com.society.maintenance.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ComplaintRequest {
    @NotBlank
    private String category;

    @NotBlank
    private String description;

    private String imageUrl;
}
