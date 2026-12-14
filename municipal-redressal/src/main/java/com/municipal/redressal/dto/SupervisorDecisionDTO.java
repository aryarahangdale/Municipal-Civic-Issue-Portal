package com.municipal.redressal.dto;

import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class SupervisorDecisionDTO {

    private Long engineerId;

    @Size(max = 1000, message = "Remarks cannot exceed 1000 characters")
    private String remarks;
}