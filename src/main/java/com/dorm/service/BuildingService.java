package com.dorm.service;

import com.dorm.exception.BuildingNotFoundException;
import com.dorm.exception.ConflictException;
import com.dorm.model.Building;
import com.dorm.repository.BuildingRepository;
import com.dorm.repository.RoomRepository;
import com.dorm.web.dto.BuildingDto;
import com.dorm.web.dto.CreateBuildingRequest;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class BuildingService {

    private final BuildingRepository repository;
    private final RoomRepository roomRepository;

    public BuildingService(BuildingRepository repository, RoomRepository roomRepository) {
        this.repository = repository;
        this.roomRepository = roomRepository;
    }

    public List<BuildingDto> findAll() {
        List<BuildingDto> result = new ArrayList<>();
        for (Building building : repository.findAll()) {
            result.add(toDto(building));
        }
        return result;
    }

    public BuildingDto findById(Long id) {
        return toDto(getBuilding(id));
    }

    public BuildingDto create(CreateBuildingRequest request) {
        Building building = new Building(request.name().trim(), request.floors());
        return toDto(repository.save(building));
    }

    public BuildingDto update(Long id, CreateBuildingRequest request) {
        Building building = getBuilding(id);
        building.setName(request.name().trim());
        building.setFloors(request.floors());
        return toDto(repository.save(building));
    }

    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new BuildingNotFoundException(id);
        }
        if (roomRepository.existsByBuildingId(id)) {
            throw new ConflictException("building " + id + " still has rooms and cannot be deleted");
        }
        repository.deleteById(id);
    }

    private Building getBuilding(Long id) {
        Optional<Building> building = repository.findById(id);
        if (building.isEmpty()) {
            throw new BuildingNotFoundException(id);
        }
        return building.get();
    }

    private BuildingDto toDto(Building building) {
        return new BuildingDto(building.getId(), building.getName(), building.getFloors());
    }
}
