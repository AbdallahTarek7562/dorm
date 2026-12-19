package com.dorm.service;

import com.dorm.exception.BuildingNotFoundException;
import com.dorm.exception.ConflictException;
import com.dorm.exception.DuplicateValueException;
import com.dorm.exception.RoomNotFoundException;
import com.dorm.model.Building;
import com.dorm.model.Room;
import com.dorm.repository.BuildingRepository;
import com.dorm.repository.RoomRepository;
import com.dorm.repository.StudentRepository;
import com.dorm.web.dto.CreateRoomRequest;
import com.dorm.web.dto.RoomDto;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class RoomService {

    private final RoomRepository repository;
    private final BuildingRepository buildingRepository;
    private final StudentRepository studentRepository;

    public RoomService(RoomRepository repository,
                       BuildingRepository buildingRepository,
                       StudentRepository studentRepository) {
        this.repository = repository;
        this.buildingRepository = buildingRepository;
        this.studentRepository = studentRepository;
    }

    // free == true: only rooms that still have at least one free bed.
    public List<RoomDto> findAll(Boolean free) {
        List<RoomDto> result = new ArrayList<>();
        for (Room room : repository.findAll()) {
            RoomDto dto = toDto(room);
            if (Boolean.TRUE.equals(free) && dto.freeBeds() == 0) {
                continue;
            }
            result.add(dto);
        }
        return result;
    }

    public RoomDto findById(Long id) {
        return toDto(getRoom(id));
    }

    public List<RoomDto> findByBuilding(Long buildingId) {
        getBuilding(buildingId);
        List<RoomDto> result = new ArrayList<>();
        for (Room room : repository.findByBuildingId(buildingId)) {
            result.add(toDto(room));
        }
        return result;
    }

    public RoomDto create(CreateRoomRequest request) {
        String number = request.number().trim();
        // Rule 5: no two rooms share the same number.
        if (repository.existsByNumberIgnoreCase(number)) {
            throw new DuplicateValueException("room", "number", number);
        }
        Building building = getBuilding(request.buildingId());
        Room room = new Room(number, request.beds(), building);
        return toDto(repository.save(room));
    }

    public RoomDto update(Long id, CreateRoomRequest request) {
        Room room = getRoom(id);
        Building building = getBuilding(request.buildingId());
        String number = request.number().trim();
        // Rule 5: no two rooms share the same number.
        if (!room.getNumber().equalsIgnoreCase(number) && repository.existsByNumberIgnoreCase(number)) {
            throw new DuplicateValueException("room", "number", number);
        }
        // Rule 2: beds cannot go below the number of students living in the room.
        long occupied = studentRepository.countByRoomId(id);
        if (request.beds() < occupied) {
            throw new ConflictException("room " + room.getNumber() + " has " + occupied
                    + " students, so it cannot have fewer than " + occupied + " beds");
        }
        room.setNumber(number);
        room.setBeds(request.beds());
        room.setBuilding(building);
        return toDto(repository.save(room));
    }

    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new RoomNotFoundException(id);
        }
        if (studentRepository.existsByRoomId(id)) {
            throw new ConflictException("room " + id + " still has students and cannot be deleted");
        }
        repository.deleteById(id);
    }

    private Room getRoom(Long id) {
        Optional<Room> room = repository.findById(id);
        if (room.isEmpty()) {
            throw new RoomNotFoundException(id);
        }
        return room.get();
    }

    private Building getBuilding(Long id) {
        Optional<Building> building = buildingRepository.findById(id);
        if (building.isEmpty()) {
            throw new BuildingNotFoundException(id);
        }
        return building.get();
    }

    private RoomDto toDto(Room room) {
        int occupied = (int) studentRepository.countByRoomId(room.getId());
        return new RoomDto(
                room.getId(),
                room.getNumber(),
                room.getBeds(),
                occupied,
                room.getBeds() - occupied,
                room.getBuilding().getId(),
                room.getBuilding().getName());
    }
}
