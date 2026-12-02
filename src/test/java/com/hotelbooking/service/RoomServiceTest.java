package com.hotelbooking.service;

import com.hotelbooking.exception.EntityNotFoundException;
import com.hotelbooking.model.Room;
import com.hotelbooking.model.RoomType;
import com.hotelbooking.repository.RoomRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RoomServiceTest {

    @Mock
    private RoomRepository roomRepository;

    @Mock
    private HotelService hotelService;

    @InjectMocks
    private RoomService roomService;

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
    void createRoomShouldSaveRoomWhenHotelExists() {
        when(roomRepository.save(any(Room.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Room result = roomService.createRoom(room);

        assertNotNull(result);
        assertEquals("101", result.getRoomNumber());

        verify(hotelService).getHotelById(1L);
        verify(roomRepository).save(room);
    }

    @Test
    void createRoomShouldFailWhenHotelDoesNotExist() {
        doThrow(new EntityNotFoundException("Отель не найден"))
                .when(hotelService).getHotelById(999L);

        Room invalidRoom = new Room(
                null,
                999L,
                "101",
                2,
                new BigDecimal("150.00"),
                RoomType.DOUBLE
        );

        assertThrows(
                EntityNotFoundException.class,
                () -> roomService.createRoom(invalidRoom)
        );

        verify(roomRepository, never()).save(any(Room.class));
    }

    @Test
    void getRoomByIdShouldReturnRoom() {
        when(roomRepository.findById(1L))
                .thenReturn(Optional.of(room));

        Room result = roomService.getRoomById(1L);

        assertEquals("101", result.getRoomNumber());
        assertEquals(new BigDecimal("150.00"), result.getPricePerNight());
    }

    @Test
    void getRoomByIdShouldThrowWhenRoomDoesNotExist() {
        when(roomRepository.findById(999L))
                .thenReturn(Optional.empty());

        assertThrows(
                EntityNotFoundException.class,
                () -> roomService.getRoomById(999L)
        );
    }

    @Test
    void updateRoomShouldUpdateExistingRoom() {
        when(roomRepository.update(room)).thenReturn(true);

        assertDoesNotThrow(() -> roomService.updateRoom(room));

        verify(roomRepository).update(room);
    }

    @Test
    void updateRoomShouldThrowWhenRoomDoesNotExist() {
        when(roomRepository.update(room)).thenReturn(false);

        assertThrows(
                EntityNotFoundException.class,
                () -> roomService.updateRoom(room)
        );
    }

    @Test
    void deleteRoomShouldDeleteExistingRoom() {
        when(roomRepository.deleteById(1L)).thenReturn(true);

        assertDoesNotThrow(() -> roomService.deleteRoom(1L));

        verify(roomRepository).deleteById(1L);
    }

    @Test
    void deleteRoomShouldThrowWhenRoomDoesNotExist() {
        when(roomRepository.deleteById(999L)).thenReturn(false);

        assertThrows(
                EntityNotFoundException.class,
                () -> roomService.deleteRoom(999L)
        );
    }
}