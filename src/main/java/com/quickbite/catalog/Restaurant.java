package com.quickbite.catalog;

import com.quickbite.shared.Identifiable;
import jakarta.persistence.*;

import java.time.Instant;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.Objects;


@Entity
public class Restaurant implements Identifiable<Long> {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String address;

    @Column(name = "time_zone", nullable = false)
    private ZoneId zone;

    @Embedded
    @AttributeOverride(name = "opens", column = @Column(name = "opens_at"))
    @AttributeOverride(name = "closes", column = @Column(name = "closes_at"))
    private OpeningHours hours;

    protected Restaurant() {
    }

    public Restaurant(String name, String address, ZoneId zone, OpeningHours hours) {
        this(null, name, address, zone, hours);
    }

    public Restaurant(Long id, String name, String address, ZoneId zone, OpeningHours openingHours) {
        this.id = id;
        this.name = Objects.requireNonNull(name, "name");
        this.address = Objects.requireNonNull(address, "address");
        this.zone = Objects.requireNonNull(zone, "zone");
        this.hours = Objects.requireNonNull(openingHours, "hours");
    }

    public boolean isOpenAt(Instant instant) {
        return hours.contains(instant.atZone(zone).toLocalTime());
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public void setOpeningHours(LocalTime opensAt, LocalTime closesAt) {
        this.hours = new OpeningHours(opensAt, closesAt);
    }

    public ZoneId getZone() {
        return zone;
    }

    public OpeningHours getHours() {
        return this.hours;
    }

    @Override
    public String toString() {
        return "Restaurant{id=" + id + ", name='" + name + "'}";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Restaurant restaurant)) return false;
        return id != null && id.equals(restaurant.id);
    }

    @Override
    public int hashCode() {
        return Restaurant.class.hashCode(); // Long.hashCode(id);
    }

}
