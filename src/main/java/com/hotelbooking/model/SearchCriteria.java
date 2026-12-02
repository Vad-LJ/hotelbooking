package com.hotelbooking.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class SearchCriteria {

    private final String city;
    private final LocalDate checkIn;
    private final LocalDate checkOut;
    private final BigDecimal minPrice;
    private final BigDecimal maxPrice;
    private final int guests;

    public SearchCriteria(
            String city,
            LocalDate checkIn,
            LocalDate checkOut,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            int guests
    ) {
        if (city == null || city.isBlank()) {
            throw new IllegalArgumentException("Город не указан");
        }

        if (checkIn == null || checkOut == null
                || !checkIn.isBefore(checkOut)) {
            throw new IllegalArgumentException("Некорректные даты");
        }

        if (minPrice != null && minPrice.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Минимальная цена не может быть отрицательной");
        }

        if (maxPrice != null && maxPrice.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Максимальная цена должна быть положительной");
        }

        if (minPrice != null && maxPrice != null
                && minPrice.compareTo(maxPrice) > 0) {
            throw new IllegalArgumentException("Минимальная цена больше максимальной");
        }

        if (guests <= 0) {
            throw new IllegalArgumentException("Количество гостей должно быть положительным");
        }

        this.city = city;
        this.checkIn = checkIn;
        this.checkOut = checkOut;
        this.minPrice = minPrice;
        this.maxPrice = maxPrice;
        this.guests = guests;
    }

    public String getCity() {
        return city;
    }

    public LocalDate getCheckIn() {
        return checkIn;
    }

    public LocalDate getCheckOut() {
        return checkOut;
    }

    public BigDecimal getMinPrice() {
        return minPrice;
    }

    public BigDecimal getMaxPrice() {
        return maxPrice;
    }

    public int getGuests() {
        return guests;
    }
}