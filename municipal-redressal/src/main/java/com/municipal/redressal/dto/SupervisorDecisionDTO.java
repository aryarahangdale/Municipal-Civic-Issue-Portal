package com.municipal.redressal.dto;

import com.municipal.redressal.entity.Priority;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class SupervisorDecisionDTO {

    private Long engineerId;

    private Priority priority;

    @Size(max = 1000, message = "Remarks cannot exceed 1000 characters")
    private String remarks;
}