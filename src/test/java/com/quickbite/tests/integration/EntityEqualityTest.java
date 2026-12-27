package com.quickbite.tests.integration;

import com.quickbite.catalog.MenuItem;
import com.quickbite.dao.MenuItemRepository;
import com.quickbite.shared.Money;
import com.quickbite.tests.shared.QuickBiteIntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@QuickBiteIntegrationTest
@Transactional
class EntityEqualityTest {

    @Autowired
    MenuItemRepository repository;

    @Test
    void unsavedItemIsStillFoundAfterSave() {
        MenuItem tea = new MenuItem(1L, "Mint tea", Money.of("2.50", "EUR"), true);
        Set<MenuItem> importBatch = new HashSet<>(Set.of(tea));

        repository.saveAndFlush(tea);

        assertNotNull(tea.getId());
        assertTrue(importBatch.contains(tea));
    }
}
