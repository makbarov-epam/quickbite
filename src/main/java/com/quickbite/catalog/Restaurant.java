package com.quickbite.catalog;

import com.quickbite.shared.Identifiable;

import java.time.Instant;
import java.time.LocalTime;
import java.time.ZoneId;


public final class Restaurant implements Identifiable<Long> {
    private final Long id;
    private String name;
    private String address;

    private final ZoneId zone;
    private OpeningHours hours;;

    public Restaurant(long id, String name, String address, ZoneId zoneId, OpeningHours openingHours) {
        this.id = id;
        this.name = name;
        this.address = address;
        this.hours = openingHours;
        this.zone = zoneId;
    }

    public boolean isOpenAt(Instant instant) {
        return hours.contains(instant.atZone(zone).toLocalTime());
    }
    public Long getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public void setOpeningHours(LocalTime opensAt, LocalTime closesAt) {
        this.hours = new OpeningHours(opensAt, closesAt);
    }
    public ZoneId getZone() {
        return zone;
    }
    public OpeningHours getHours() {
        return this.hours;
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
