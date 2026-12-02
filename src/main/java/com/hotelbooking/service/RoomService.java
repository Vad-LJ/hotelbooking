

package com.hotelbooking.service;

import com.hotelbooking.exception.EntityNotFoundException;
import com.hotelbooking.model.Room;
import com.hotelbooking.model.SearchCriteria;
import com.hotelbooking.repository.RoomJpaRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class RoomService {

    private final RoomJpaRepository roomRepository;
    private final HotelService hotelService;

    public RoomService(RoomJpaRepository roomRepository,
                       HotelService hotelService) {
        this.roomRepository = roomRepository;
        this.hotelService = hotelService;
    }

    public Room createRoom(Room room) {
        hotelService.getHotelById(room.getHotelId());
        return roomRepository.save(room);
    }

    public Room getRoomById(Long id) {
        return roomRepository.findById(id)
                .orElseThrow(() ->
                        new EntityNotFoundException("Номер не найден: " + id));
    }

    public List<Room> getAllRooms() {
        return roomRepository.findAll();
    }

    public List<Room> getRoomsByHotelId(Long hotelId) {
        hotelService.getHotelById(hotelId);
        return roomRepository.findByHotelId(hotelId);
    }

    public Room updateRoom(Room room) {
        if (room.getId() == null) {
            throw new IllegalArgumentException("ID номера не задан");
        }

        getRoomById(room.getId());
        hotelService.getHotelById(room.getHotelId());

        return roomRepository.save(room);
    }

    public void deleteRoom(Long id) {
        getRoomById(id);
        roomRepository.deleteById(id);
    }

    public List<Room> searchAvailableRooms(SearchCriteria criteria) {
        if (criteria == null) {
            throw new IllegalArgumentException("Параметры поиска не заданы");
        }

        BigDecimal minPrice = criteria.getMinPrice() != null
                ? criteria.getMinPrice()
                : BigDecimal.ZERO;

        BigDecimal maxPrice = criteria.getMaxPrice() != null
                ? criteria.getMaxPrice()
                : new BigDecimal("9999999999.99");

        return roomRepository.searchAvailableRooms(
                criteria.getCity(),
                criteria.getCheckIn(),
                criteria.getCheckOut(),
                minPrice,
                maxPrice,
                criteria.getGuests()
        );
    }
}
