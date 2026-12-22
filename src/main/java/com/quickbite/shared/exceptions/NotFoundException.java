package com.quickbite.shared.exceptions;

public class NotFoundException extends QuickBiteException {
    private final String type;
    private final Object id;
    public NotFoundException(String type, Object id) {
        super(type + " not found: " + id);
        this.type = type;
        this.id = id;
    }
    public String getType() {
        return type;
    }
    public Object getId() {
        return id;
    }
}