package com.quickbite.dao;

import com.quickbite.shared.Identifiable;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;

public class InMemoryRepository<T extends Identifiable<ID>, ID> {
    private final Map<ID, T> store = new ConcurrentHashMap<>();

    public T save(T entity) {
        Objects.requireNonNull(entity.getId(), "entity id");
        store.put(entity.getId(), entity);
        return entity;
    }
    public T remove(ID id) {
        Objects.requireNonNull(id, "entity id");
        return store.remove(id);
    }

    public void saveAll(Collection<? extends T> entities) {
        entities.forEach(this::save);
    }

    public Optional<T> findById(ID id) {
        return Optional.ofNullable(store.get(id));
    }

    public List<T> findAll() {
        return List.copyOf(store.values());
    }
    public List<T> findAll(Predicate<? super T> filter) {
        return store.values().stream().filter(filter).toList();
    }
    public int count() {
        return store.size();
    }
}
