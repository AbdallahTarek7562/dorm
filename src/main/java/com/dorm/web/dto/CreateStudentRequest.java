package com.dorm.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CreateStudentRequest(

        @NotBlank(message = "name is required")
        @Size(max = 255, message = "name must be at most 255 characters")
        String name,

        @NotBlank(message = "universityId is required")
        @Pattern(regexp = "\\d{8}", message = "universityId must be exactly 8 digits")
        String universityId,

        @NotBlank(message = "faculty is required")
        @Size(max = 80, message = "faculty must be at most 80 characters")
        String faculty,

        @NotNull(message = "roomId is required")
        Long roomId
) {
}
