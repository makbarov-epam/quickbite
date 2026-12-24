package com.quickbite.ordering;

public record OrderLimits(int maxLines, int maxQuantityPerLine) {
    public OrderLimits {
        if (maxLines < 1 || maxQuantityPerLine < 1) {
            throw new IllegalArgumentException("limits must be positive");
        }
    }
}
