
package com.hotelbooking.service;

import com.hotelbooking.exception.BookingException;
import com.hotelbooking.exception.EntityNotFoundException;
import com.hotelbooking.model.Booking;
import com.hotelbooking.model.BookingStatus;
import com.hotelbooking.model.Room;
import com.hotelbooking.repository.BookingJpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class BookingService {

    private final BookingJpaRepository bookingRepository;
    private final RoomService roomService;

    public BookingService(BookingJpaRepository bookingRepository,
                          RoomService roomService) {
        this.bookingRepository = bookingRepository;
        this.roomService = roomService;
    }

    @Transactional
    public Booking createBooking(Long roomId,
                                 String guestName,
                                 String guestPhone,
                                 String guestEmail,
                                 LocalDate checkIn,
                                 LocalDate checkOut) {

        Room room = roomService.getRoomById(roomId);

        if (checkIn == null || checkOut == null
                || !checkIn.isBefore(checkOut)) {
            throw new BookingException("Некорректные даты бронирования");
        }

        boolean overlapping = bookingRepository.existsOverlappingBooking(
                roomId, checkIn, checkOut);

        if (overlapping) {
            throw new BookingException(
                    "Номер уже забронирован на выбранные даты");
        }

        long nights = ChronoUnit.DAYS.between(checkIn, checkOut);

        BigDecimal totalPrice = room.getPricePerNight()
                .multiply(BigDecimal.valueOf(nights));

        Booking booking = new Booking(
                null,
                roomId,
                guestName,
                guestPhone,
                guestEmail,
                checkIn,
                checkOut,
                totalPrice,
                BookingStatus.CONFIRMED
        );

        return bookingRepository.save(booking);
    }

    public Booking getBookingById(Long id) {
        return bookingRepository.findById(id)
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "Бронирование не найдено: " + id));
    }

    public List<Booking> getAllBookings() {
        return bookingRepository.findAll();
    }

    public List<Booking> getBookingsByRoomId(Long roomId) {
        roomService.getRoomById(roomId);
        return bookingRepository.findByRoomId(roomId);
    }

    @Transactional
    public Booking cancelBooking(Long id) {
        Booking booking = getBookingById(id);

        if (booking.getStatus() == BookingStatus.CANCELLED) {
            throw new BookingException(
                    "Бронирование уже отменено");
        }

        booking.cancel();

        return bookingRepository.save(booking);
    }

    public void deleteBooking(Long id) {
        if (!bookingRepository.existsById(id)) {
            throw new EntityNotFoundException(
                    "Бронирование не найдено: " + id);
        }

        bookingRepository.deleteById(id);
    }

    public boolean existsOverlappingBooking(Long roomId,
                                            LocalDate checkIn,
                                            LocalDate checkOut) {
        return bookingRepository.existsOverlappingBooking(
                roomId, checkIn, checkOut);
    }
}
