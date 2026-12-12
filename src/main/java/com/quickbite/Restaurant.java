package com.quickbite;

import com.quickbite.model.Identifiable;

import java.time.LocalTime;

public final class Restaurant implements Identifiable<Long> {
    private final Long id;
    private String name;
    private String address;
    private LocalTime opensAt;
    private LocalTime closesAt;

    public Restaurant(long id, String name, String address, LocalTime opensAt, LocalTime closesAt) {
        this.id = id;
        this.name = name;
        this.address = address;
        this.opensAt = opensAt;
        this.closesAt = closesAt;
    }

    public boolean isOpenAt(LocalTime time) {
        return !time.isBefore(opensAt)
                && time.isBefore(closesAt);
    }
    public Long getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public LocalTime getOpensAt() { return opensAt; }
    public LocalTime getClosesAt() { return closesAt; }
    public void setOpeningHours(LocalTime opensAt, LocalTime closesAt) {
        this.opensAt = opensAt;
        this.closesAt = closesAt;
    }
    @Override public String toString() { return "Restaurant{id=" + id + ", name='" + name + "'}"; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Restaurant restaurant)) return false;

        return id == restaurant.id;
    }
    @Override
    public int hashCode() {
        return Long.hashCode(id);
    }

}
