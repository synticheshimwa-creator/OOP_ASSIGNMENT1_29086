package com.auca.exceptions;
public class DuplicateRecordException extends Exception {
    public DuplicateRecordException(String field, String value) {
        super("Duplicate " + field + ": '" + value + "' already exists.");
    }
}
