package com.quickbite.exceptions;

public class ItemUnavailableException extends QuickBiteException {
    private final long menuItemId;
    public ItemUnavailableException(long menuItemId, String name) {
        super("Menu item not available: " + name + " (" + menuItemId + ")");
        this.menuItemId = menuItemId;
    }
    public long getMenuItemId() {
        return menuItemId;
    }
}
