package com.dorm.exception;

public class StudentNotFoundException extends RuntimeException {

    public StudentNotFoundException(Long id) {
        super("no student with id " + id);
    }
}
