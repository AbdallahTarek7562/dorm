package com.dorm.exception;

public class RoomNotFoundException extends RuntimeException {

    public RoomNotFoundException(Long id) {
        super("no room with id " + id);
    }
}
