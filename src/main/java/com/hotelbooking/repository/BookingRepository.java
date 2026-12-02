
package com.hotelbooking.repository;

import com.hotelbooking.model.Booking;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface BookingRepository {

    // Сохранение нового бронирования
    Booking save(Booking booking);

    // Поиск бронирования по ID
    Optional<Booking> findById(Long id);

    // Получение всех бронирований
    List<Booking> findAll();

    // Получение бронирований конкретного номера
    List<Booking> findByRoomId(Long roomId);

    // Проверка наличия пересекающихся бронирований
    boolean existsOverlappingBooking(
            Long roomId,
            LocalDate checkIn,
            LocalDate checkOut
    );

    // Обновление бронирования
    boolean update(Booking booking);

    // Отмена бронирования
    boolean cancel(Long id);

    // Удаление бронирования
    boolean deleteById(Long id);
}
