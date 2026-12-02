
package com.hotelbooking.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

@Entity
@Table(name = "rooms")
public class Room {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @Column(name = "hotel_id", nullable = false)
    private Long hotelId;

    @NotBlank
    @Column(name = "room_number", nullable = false)
    private String roomNumber;

    @Min(1)
    @Column(nullable = false)
    private int capacity;

    @NotNull
    @DecimalMin(value = "0.00", inclusive = false)
    @Column(name = "price_per_night", nullable = false)
    private BigDecimal pricePerNight;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "room_type", nullable = false)
    private RoomType roomType;

    public Room() {
    }

    public Room(Long id, Long hotelId, String roomNumber,
                int capacity, BigDecimal pricePerNight, RoomType roomType) {
        if (hotelId == null || hotelId <= 0) {
            throw new IllegalArgumentException("Некорректный ID отеля");
        }
        if (roomNumber == null || roomNumber.isBlank()) {
            throw new IllegalArgumentException("Номер комнаты не может быть пустым");
        }
        if (capacity <= 0) {
            throw new IllegalArgumentException("Вместимость должна быть положительной");
        }
        if (pricePerNight == null || pricePerNight.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Цена должна быть положительной");
        }
        if (roomType == null) {
            throw new IllegalArgumentException("Тип комнаты не задан");
        }

        this.id = id;
        this.hotelId = hotelId;
        this.roomNumber = roomNumber;
        this.capacity = capacity;
        this.pricePerNight = pricePerNight;
        this.roomType = roomType;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getHotelId() {
        return hotelId;
    }

    public String getRoomNumber() {
        return roomNumber;
    }

    public void setRoomNumber(String roomNumber) {
        this.roomNumber = roomNumber;
    }

    public int getCapacity() {
        return capacity;
    }

    public void setCapacity(int capacity) {
        this.capacity = capacity;
    }

    public BigDecimal getPricePerNight() {
        return pricePerNight;
    }

    public void setPricePerNight(BigDecimal pricePerNight) {
        this.pricePerNight = pricePerNight;
    }

    public RoomType getRoomType() {
        return roomType;
    }

    public void setRoomType(RoomType roomType) {
        this.roomType = roomType;
    }
}
