package com.dorm.web;

import com.dorm.service.BuildingService;
import com.dorm.service.RoomService;
import com.dorm.web.dto.BuildingDto;
import com.dorm.web.dto.CreateBuildingRequest;
import com.dorm.web.dto.RoomDto;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/buildings")
public class BuildingController {

    private final BuildingService service;
    private final RoomService roomService;

    public BuildingController(BuildingService service, RoomService roomService) {
        this.service = service;
        this.roomService = roomService;
    }

    @GetMapping
    public List<BuildingDto> findAll() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public BuildingDto findById(@PathVariable Long id) {
        return service.findById(id);
    }

    @GetMapping("/{id}/rooms")
    public List<RoomDto> findRooms(@PathVariable Long id) {
        return roomService.findByBuilding(id);
    }

    @PostMapping
    public ResponseEntity<BuildingDto> create(@Valid @RequestBody CreateBuildingRequest request) {
        BuildingDto created = service.create(request);
        return ResponseEntity
                .created(URI.create("/api/buildings/" + created.id()))
                .body(created);
    }

    @PutMapping("/{id}")
    public BuildingDto update(@PathVariable Long id, @Valid @RequestBody CreateBuildingRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
