package com.quickbite.dao;

import com.quickbite.catalog.MenuItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface MenuItemRepository extends JpaRepository<MenuItem, Long> {
    List<MenuItem> findByRestaurantIdOrderById(long restaurantId);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Transactional
    @Query(value = """
            UPDATE menu_item
            SET portions_left = CASE WHEN portions_left = -1 THEN -1 ELSE portions_left - :quantity END
            WHERE id = :id AND available = true
              AND (portions_left = -1 OR portions_left >= :quantity)
            """, nativeQuery = true)
    int reserve(@Param("id") long id, @Param("quantity") int quantity);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Transactional
    @Query(value = """
            UPDATE menu_item
            SET portions_left = CASE WHEN portions_left = -1 THEN -1 ELSE portions_left + :quantity END
            WHERE id = :id
            """, nativeQuery = true)
    int release(@Param("id") long id, @Param("quantity") int quantity);
}
