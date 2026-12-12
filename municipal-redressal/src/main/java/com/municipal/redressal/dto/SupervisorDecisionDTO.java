package com.municipal.redressal.dto;

import jakarta.validation.constraints.Size;

public class SupervisorDecisionDTO {

    private Long engineerId;

    @Size(max = 1000, message = "Remarks cannot exceed 1000 characters")
    private String remarks;

    public Long getEngineerId() { return engineerId; }
    public void setEngineerId(Long engineerId) { this.engineerId = engineerId; }

    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }
}