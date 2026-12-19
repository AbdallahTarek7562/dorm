package com.dorm.web.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateBuildingRequest(

        @NotBlank(message = "name is required")
        @Size(max = 60, message = "name must be at most 60 characters")
        String name,

        @NotNull(message = "floors is required")
        @Min(value = 1, message = "floors must be at least 1")
        @Max(value = 20, message = "floors must be at most 20")
        Integer floors
) {
}
