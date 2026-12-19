package com.dorm.service;

import com.dorm.exception.ConflictException;
import com.dorm.exception.DuplicateValueException;
import com.dorm.exception.RoomNotFoundException;
import com.dorm.exception.StudentNotFoundException;
import com.dorm.model.Room;
import com.dorm.model.Student;
import com.dorm.repository.RoomRepository;
import com.dorm.repository.StudentRepository;
import com.dorm.web.dto.CreateStudentRequest;
import com.dorm.web.dto.StudentDto;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class StudentService {

    private final StudentRepository repository;
    private final RoomRepository roomRepository;

    public StudentService(StudentRepository repository, RoomRepository roomRepository) {
        this.repository = repository;
        this.roomRepository = roomRepository;
    }

    public List<StudentDto> findAll() {
        return toDtos(repository.findAll());
    }

    public StudentDto findById(Long id) {
        return toDto(getStudent(id));
    }

    public List<StudentDto> findByRoom(Long roomId) {
        getRoom(roomId);
        return toDtos(repository.findByRoomId(roomId));
    }

    public StudentDto create(CreateStudentRequest request) {
        // Rule 4: no two students share the same university id.
        if (repository.existsByUniversityId(request.universityId())) {
            throw new DuplicateValueException("student", "universityId", request.universityId());
        }
        Room room = getRoom(request.roomId());
        checkRoomHasFreeBed(room);
        Student student = new Student(request.name().trim(), request.universityId(),
                request.faculty().trim(), room);
        return toDto(repository.save(student));
    }

    public StudentDto update(Long id, CreateStudentRequest request) {
        Student student = getStudent(id);
        // Rule 4: no two students share the same university id.
        if (!student.getUniversityId().equals(request.universityId())
                && repository.existsByUniversityId(request.universityId())) {
            throw new DuplicateValueException("student", "universityId", request.universityId());
        }
        Room room = getRoom(request.roomId());
        // Staying in the same room is fine here; changing room needs a free bed.
        if (!room.getId().equals(student.getRoom().getId())) {
            checkRoomHasFreeBed(room);
        }
        student.setName(request.name().trim());
        student.setUniversityId(request.universityId());
        student.setFaculty(request.faculty().trim());
        student.setRoom(room);
        return toDto(repository.save(student));
    }

    public StudentDto move(Long id, Long roomId) {
        Student student = getStudent(id);
        Room room = getRoom(roomId);
        // Rule 3: moving a student to the room they already live in.
        if (room.getId().equals(student.getRoom().getId())) {
            throw new ConflictException("student " + id + " already lives in room " + room.getNumber());
        }
        checkRoomHasFreeBed(room);
        student.setRoom(room);
        return toDto(repository.save(student));
    }

    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new StudentNotFoundException(id);
        }
        repository.deleteById(id);
    }

    // Rule 1: a room cannot hold more students than its beds (on add and on move).
    private void checkRoomHasFreeBed(Room room) {
        long occupied = repository.countByRoomId(room.getId());
        if (occupied >= room.getBeds()) {
            throw new ConflictException("room " + room.getNumber() + " is full ("
                    + occupied + " of " + room.getBeds() + " beds taken)");
        }
    }

    private Student getStudent(Long id) {
        Optional<Student> student = repository.findById(id);
        if (student.isEmpty()) {
            throw new StudentNotFoundException(id);
        }
        return student.get();
    }

    private Room getRoom(Long id) {
        Optional<Room> room = roomRepository.findById(id);
        if (room.isEmpty()) {
            throw new RoomNotFoundException(id);
        }
        return room.get();
    }

    private List<StudentDto> toDtos(List<Student> students) {
        List<StudentDto> result = new ArrayList<>();
        for (Student student : students) {
            result.add(toDto(student));
        }
        return result;
    }

    private StudentDto toDto(Student student) {
        return new StudentDto(
                student.getId(),
                student.getName(),
                student.getUniversityId(),
                student.getFaculty(),
                student.getRoom().getId(),
                student.getRoom().getNumber(),
                student.getRoom().getBuilding().getName());
    }
}
