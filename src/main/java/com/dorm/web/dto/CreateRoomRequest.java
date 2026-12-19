package com.dorm.web.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateRoomRequest(

        @NotBlank(message = "number is required")
        @Size(max = 10, message = "number must be at most 10 characters")
        String number,

        @NotNull(message = "beds is required")
        @Min(value = 1, message = "beds must be at least 1")
        @Max(value = 6, message = "beds must be at most 6")
        Integer beds,

        @NotNull(message = "buildingId is required")
        Long buildingId
) {
}
