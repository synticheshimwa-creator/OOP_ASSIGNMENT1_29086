package com.auca.exceptions;
public class ValidationException extends Exception {
    private final String fieldName;
    public ValidationException(String fieldName, String message) {
        super(message); this.fieldName = fieldName;
    }
    public ValidationException(String message) { this(null, message); }
    public String getFieldName() { return fieldName; }
}
