package com.dorm.web.dto;

public record StudentDto(
        Long id,
        String name,
        String universityId,
        String faculty,
        Long roomId,
        String roomNumber,
        String buildingName
) {
}
