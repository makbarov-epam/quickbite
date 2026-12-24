package com.quickbite.shared;

import com.quickbite.ordering.web.dto.OrderLineRequest;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class DistinctMenuItemsValidator implements ConstraintValidator<DistinctMenuItems, List<OrderLineRequest>> {
    @Override
    public boolean isValid(List<OrderLineRequest> lines, ConstraintValidatorContext context) {
        if (lines == null) {
            return true;
        }
        Set<Long> seen = new HashSet<>();
        for (OrderLineRequest line : lines) {
            if (line != null
                    && line.menuItemId() != null
                    && !seen.add(line.menuItemId())) {
                return false;
            }
        }
        return true;
    }
}