package com.dorm.web.dto;

import jakarta.validation.constraints.NotNull;

public record MoveStudentRequest(

        @NotNull(message = "roomId is required")
        Long roomId
) {
}
