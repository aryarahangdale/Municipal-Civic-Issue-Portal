package com.municipal.redressal.dto;

import com.municipal.redressal.entity.ComplaintStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class SupervisorDecisionDTO {

    @NotNull(message = "Decision is required")
    private ComplaintStatus decision;

    @NotBlank(message = "Remarks are required")
    @Size(max = 1000)
    private String remarks;

    public ComplaintStatus getDecision() {
        return decision;
    }

    public void setDecision(ComplaintStatus decision) {
        this.decision = decision;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }
}