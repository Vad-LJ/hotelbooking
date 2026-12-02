package com.hotelbooking.service;

import com.hotelbooking.model.*;
import com.hotelbooking.repository.BookingRepository;
import com.hotelbooking.exception.BookingException;
import com.hotelbooking.exception.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookingServiceTest {

    @Mock
    private BookingRepository bookingRepository;

    @Mock
    private RoomService roomService;

    @InjectMocks
    private BookingService bookingService;

    private Room room;

    @BeforeEach
    void setUp() {
        room = new Room(
                1L,
                1L,
                "101",
                2,
                new BigDecimal("150.00"),
                RoomType.DOUBLE
        );
    }

    @Test
    void createBookingShouldCalculateCorrectPrice() {
        // Подготавливаем тестовые данные
        when(roomService.getRoomById(1L)).thenReturn(room);
        when(bookingRepository.existsOverlappingBooking(
                1L,
                LocalDate.of(2026, 12, 20),
                LocalDate.of(2026, 12, 25)
        )).thenReturn(false);

        when(bookingRepository.save(any(Booking.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Выполняем создание бронирования
        Booking booking = bookingService.createBooking(
                1L,
                "Test Guest",
                "+79990000000",
                "test@example.com",
                LocalDate.of(2026, 12, 20),
                LocalDate.of(2026, 12, 25)
        );

        // Проверяем результат
        assertEquals(new BigDecimal("750.00"), booking.getTotalPrice());
        assertEquals(BookingStatus.CONFIRMED, booking.getStatus());
        assertEquals("Test Guest", booking.getGuestName());

        verify(bookingRepository).save(any(Booking.class));
    }

    @Test
    void createBookingShouldFailWhenDatesOverlap() {
        // Подготавливаем тестовые данные
        when(roomService.getRoomById(1L)).thenReturn(room);

        when(bookingRepository.existsOverlappingBooking(
                1L,
                LocalDate.of(2026, 12, 20),
                LocalDate.of(2026, 12, 25)
        )).thenReturn(true);

        // Проверяем, что при конфликте возникает исключение
        assertThrows(
                BookingException.class,
                () -> bookingService.createBooking(
                        1L,
                        "Test Guest",
                        "+79990000000",
                        "test@example.com",
                        LocalDate.of(2026, 12, 20),
                        LocalDate.of(2026, 12, 25)
                )
        );

        // Проверяем, что бронирование не было сохранено
        verify(bookingRepository, never()).save(any(Booking.class));
    }

    @Test
    void createBookingShouldFailWhenDatesAreInvalid() {
        when(roomService.getRoomById(1L)).thenReturn(room);

        assertThrows(
                BookingException.class,
                () -> bookingService.createBooking(
                        1L,
                        "Test Guest",
                        "+79990000000",
                        "test@example.com",
                        LocalDate.of(2026, 12, 25),
                        LocalDate.of(2026, 12, 20)
                )
        );

        verify(bookingRepository, never())
                .existsOverlappingBooking(anyLong(), any(), any());

        verify(bookingRepository, never()).save(any(Booking.class));
    }

    @Test
    void createBookingShouldFailWhenRoomDoesNotExist() {
        when(roomService.getRoomById(999L))
                .thenThrow(new EntityNotFoundException("Номер не найден"));

        assertThrows(
                EntityNotFoundException.class,
                () -> bookingService.createBooking(
                        999L,
                        "Test Guest",
                        "+79990000000",
                        "test@example.com",
                        LocalDate.of(2026, 12, 20),
                        LocalDate.of(2026, 12, 25)
                )
        );

        verify(bookingRepository, never()).save(any(Booking.class));
    }

    @Test
    void cancelBookingShouldChangeStatusToCancelled() {
        Booking booking = new Booking(
                1L,
                1L,
                "Test Guest",
                "+79990000000",
                "test@example.com",
                LocalDate.of(2026, 12, 20),
                LocalDate.of(2026, 12, 25),
                new BigDecimal("750.00"),
                BookingStatus.CONFIRMED
        );

        when(bookingRepository.findById(1L))
                .thenReturn(Optional.of(booking));

        when(bookingRepository.cancel(1L))
                .thenReturn(true);

        bookingService.cancelBooking(1L);

        verify(bookingRepository).cancel(1L);
    }
}