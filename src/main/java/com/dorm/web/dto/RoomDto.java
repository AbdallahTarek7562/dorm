package com.dorm.web.dto;

public record RoomDto(
        Long id,
        String number,
        int beds,
        int occupiedBeds,
        int freeBeds,
        Long buildingId,
        String buildingName
) {
}
