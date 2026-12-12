package com.quickbite.exceptions;

public abstract class QuickBiteException extends RuntimeException {
    protected QuickBiteException(String message) {
        super(message);
    }
}