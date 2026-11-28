package com.quickbite;

import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class MenuItemEqualityTest {

    @Test
    void reimportedMenuItemCountsOnce() {
        MenuItem monday = new MenuItem(101, 1, "Plov", 8.50, true);
        MenuItem tuesday = new MenuItem(101, 1, "Plov", 8.50, true); // same item, re-imported
        Map<MenuItem, Integer> popularity = new HashMap<>();
        popularity.merge(monday, 1, Integer::sum);
        popularity.merge(tuesday, 1, Integer::sum);
        assertEquals(1, popularity.size(), "Plov should appear once");
    }


    @Test
    void favouritesStillContainItemAfterReimport() {
        Set<MenuItem> favourites = new HashSet<>();
        favourites.add(new MenuItem(101, 1, "Plov", 8.50, true));
        assertTrue(favourites.contains(new MenuItem(101, 1, "PlovV2", 9.90, true)));
    }
}
