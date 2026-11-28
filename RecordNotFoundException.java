package com.auca.exceptions;
public class RecordNotFoundException extends Exception {
    public RecordNotFoundException(String entity, String id) {
        super(entity + " with ID '" + id + "' was not found.");
    }
}
