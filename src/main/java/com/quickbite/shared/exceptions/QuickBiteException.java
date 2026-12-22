package com.quickbite.shared.exceptions;

public abstract class QuickBiteException extends RuntimeException {
    protected QuickBiteException(String message) {
        super(message);
    }
}