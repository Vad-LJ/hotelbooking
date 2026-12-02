package com.hotelbooking.service;

import com.hotelbooking.exception.EntityNotFoundException;
import com.hotelbooking.model.Hotel;
import com.hotelbooking.repository.HotelRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class HotelServiceTest {

    @Mock
    private HotelRepository hotelRepository;

    @InjectMocks
    private HotelService hotelService;

    private Hotel hotel;

    @BeforeEach
    void setUp() {
        hotel = new Hotel(
                1L,
                "Grand Hotel",
                "Luxury hotel",
                "Main Street 10",
                "Moscow",
                5
        );
    }

    @Test
    void createHotelShouldSaveHotel() {
        when(hotelRepository.save(any(Hotel.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Hotel result = hotelService.createHotel(hotel);

        assertNotNull(result);
        assertEquals("Grand Hotel", result.getName());

        verify(hotelRepository).save(hotel);
    }

    @Test
    void getHotelByIdShouldReturnHotel() {
        when(hotelRepository.findById(1L))
                .thenReturn(Optional.of(hotel));

        Hotel result = hotelService.getHotelById(1L);

        assertEquals("Grand Hotel", result.getName());
        assertEquals(5, result.getStarRating());
    }

    @Test
    void getHotelByIdShouldThrowWhenHotelDoesNotExist() {
        when(hotelRepository.findById(999L))
                .thenReturn(Optional.empty());

        assertThrows(
                EntityNotFoundException.class,
                () -> hotelService.getHotelById(999L)
        );
    }

    @Test
    void updateHotelShouldUpdateExistingHotel() {
        when(hotelRepository.update(hotel)).thenReturn(true);

        assertDoesNotThrow(() -> hotelService.updateHotel(hotel));

        verify(hotelRepository).update(hotel);
    }

    @Test
    void updateHotelShouldThrowWhenHotelDoesNotExist() {
        when(hotelRepository.update(hotel)).thenReturn(false);

        assertThrows(
                EntityNotFoundException.class,
                () -> hotelService.updateHotel(hotel)
        );
    }

    @Test
    void deleteHotelShouldDeleteExistingHotel() {
        when(hotelRepository.deleteById(1L)).thenReturn(true);

        assertDoesNotThrow(() -> hotelService.deleteHotel(1L));

        verify(hotelRepository).deleteById(1L);
    }

    @Test
    void deleteHotelShouldThrowWhenHotelDoesNotExist() {
        when(hotelRepository.deleteById(999L)).thenReturn(false);

        assertThrows(
                EntityNotFoundException.class,
                () -> hotelService.deleteHotel(999L)
        );
    }
}