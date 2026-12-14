package com.municipal.redressal.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

@Data
public class ComplaintDTO {

    @NotNull(message = "Ward is required")
    private Long wardId;

    @NotNull(message = "Category is required")
    private Long categoryId;

    @NotBlank(message = "Landmark is required")
    @Size(max = 160, message = "Landmark must be under 160 characters")
    private String landmark;

    @NotBlank(message = "Description is required")
    @Size(max = 2000, message = "Description must be under 2000 characters")
    private String description;

    private MultipartFile photo;
}