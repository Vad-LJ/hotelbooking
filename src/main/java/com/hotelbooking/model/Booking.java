
package com.hotelbooking.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "bookings")
public class Booking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @Column(name = "room_id", nullable = false)
    private Long roomId;

    @NotBlank
    @Column(name = "guest_name", nullable = false)
    private String guestName;

    @NotBlank
    @Column(name = "guest_phone", nullable = false)
    private String guestPhone;

    @Column(name = "guest_email")
    private String guestEmail;

    @NotNull
    @Column(name = "check_in", nullable = false)
    private LocalDate checkIn;

    @NotNull
    @Column(name = "check_out", nullable = false)
    private LocalDate checkOut;

    @NotNull
    @DecimalMin(value = "0.00")
    @Column(name = "total_price", nullable = false)
    private BigDecimal totalPrice;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private BookingStatus status;

    public Booking() {
    }

    public Booking(Long id, Long roomId, String guestName,
                   String guestPhone, String guestEmail,
                   LocalDate checkIn, LocalDate checkOut,
                   BigDecimal totalPrice, BookingStatus status) {

        if (roomId == null || roomId <= 0) {
            throw new IllegalArgumentException("Некорректный ID номера");
        }
        if (guestName == null || guestName.isBlank()) {
            throw new IllegalArgumentException("Имя гостя не может быть пустым");
        }
        if (guestPhone == null || guestPhone.isBlank()) {
            throw new IllegalArgumentException("Телефон гостя не может быть пустым");
        }
        if (checkIn == null || checkOut == null || !checkIn.isBefore(checkOut)) {
            throw new IllegalArgumentException("Некорректные даты бронирования");
        }
        if (totalPrice == null || totalPrice.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Стоимость не может быть отрицательной");
        }
        if (status == null) {
            throw new IllegalArgumentException("Статус бронирования не задан");
        }

        this.id = id;
        this.roomId = roomId;
        this.guestName = guestName;
        this.guestPhone = guestPhone;
        this.guestEmail = guestEmail;
        this.checkIn = checkIn;
        this.checkOut = checkOut;
        this.totalPrice = totalPrice;
        this.status = status;
    }

    public Long getId() {
        return id;
    }

    public Long getRoomId() {
        return roomId;
    }

    public String getGuestName() {
        return guestName;
    }

    public String getGuestPhone() {
        return guestPhone;
    }

    public String getGuestEmail() {
        return guestEmail;
    }

    public LocalDate getCheckIn() {
        return checkIn;
    }

    public LocalDate getCheckOut() {
        return checkOut;
    }

    public BigDecimal getTotalPrice() {
        return totalPrice;
    }

    public BookingStatus getStatus() {
        return status;
    }

    public void cancel() {
        if (status == BookingStatus.CANCELLED) {
            throw new IllegalStateException("Бронирование уже отменено");
        }
        status = BookingStatus.CANCELLED;
    }
}
