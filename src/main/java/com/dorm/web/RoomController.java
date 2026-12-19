package com.dorm.web;

import com.dorm.service.RoomService;
import com.dorm.service.StudentService;
import com.dorm.web.dto.CreateRoomRequest;
import com.dorm.web.dto.RoomDto;
import com.dorm.web.dto.StudentDto;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/rooms")
public class RoomController {

    private final RoomService service;
    private final StudentService studentService;

    public RoomController(RoomService service, StudentService studentService) {
        this.service = service;
        this.studentService = studentService;
    }

    // GET /api/rooms           -> every room
    // GET /api/rooms?free=true -> only rooms with a free bed
    @GetMapping
    public List<RoomDto> findAll(@RequestParam(required = false) Boolean free) {
        return service.findAll(free);
    }

    @GetMapping("/{id}")
    public RoomDto findById(@PathVariable Long id) {
        return service.findById(id);
    }

    @GetMapping("/{id}/students")
    public List<StudentDto> findStudents(@PathVariable Long id) {
        return studentService.findByRoom(id);
    }

    @PostMapping
    public ResponseEntity<RoomDto> create(@Valid @RequestBody CreateRoomRequest request) {
        RoomDto created = service.create(request);
        return ResponseEntity
                .created(URI.create("/api/rooms/" + created.id()))
                .body(created);
    }

    @PutMapping("/{id}")
    public RoomDto update(@PathVariable Long id, @Valid @RequestBody CreateRoomRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
