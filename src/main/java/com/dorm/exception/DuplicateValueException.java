package com.dorm.exception;

public class DuplicateValueException extends RuntimeException {

    public DuplicateValueException(String entity, String field, String value) {
        super("a " + entity + " with the " + field + " '" + value + "' already exists");
    }
}
