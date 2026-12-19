package com.dorm.exception;

public class BuildingNotFoundException extends RuntimeException {

    public BuildingNotFoundException(Long id) {
        super("no building with id " + id);
    }
}
