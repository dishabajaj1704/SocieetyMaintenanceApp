package com.society.maintenance.dto;

import com.society.maintenance.model.ComplaintStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class UpdateComplaintStatusRequest {
    @NotNull
    private ComplaintStatus status;
}
