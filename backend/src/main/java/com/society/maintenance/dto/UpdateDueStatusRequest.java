package com.society.maintenance.dto;

import com.society.maintenance.model.DueStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class UpdateDueStatusRequest {
    @NotNull
    private DueStatus status;
}
