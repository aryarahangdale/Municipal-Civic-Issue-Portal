package com.municipal.redressal.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

@Data
public class StatusUpdateDTO {

    @NotBlank(message = "Remarks are required")
    @Size(max = 1000)
    private String remarks;

    private MultipartFile proofPhoto;
}