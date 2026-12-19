package com.dorm.repository;

import com.dorm.model.Room;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RoomRepository extends JpaRepository<Room, Long> {

    boolean existsByNumberIgnoreCase(String number);

    List<Room> findByBuildingId(Long buildingId);

    boolean existsByBuildingId(Long buildingId);
}
