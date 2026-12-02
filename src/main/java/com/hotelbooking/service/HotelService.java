

package com.hotelbooking.service;

import com.hotelbooking.exception.EntityNotFoundException;
import com.hotelbooking.model.Hotel;
import com.hotelbooking.repository.HotelJpaRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class HotelService {

    private final HotelJpaRepository hotelRepository;

    public HotelService(HotelJpaRepository hotelRepository) {
        this.hotelRepository = hotelRepository;
    }

    public Hotel createHotel(Hotel hotel) {
        return hotelRepository.save(hotel);
    }

    public Hotel getHotelById(Long id) {
        return hotelRepository.findById(id)
                .orElseThrow(() ->
                        new EntityNotFoundException("Отель не найден: " + id));
    }

    public List<Hotel> getAllHotels() {
        return hotelRepository.findAll();
    }

    public Hotel updateHotel(Hotel hotel) {
        if (hotel.getId() == null) {
            throw new IllegalArgumentException("ID отеля не задан");
        }

        if (!hotelRepository.existsById(hotel.getId())) {
            throw new EntityNotFoundException(
                    "Отель не найден: " + hotel.getId());
        }

        return hotelRepository.save(hotel);
    }

    public void deleteHotel(Long id) {
        if (!hotelRepository.existsById(id)) {
            throw new EntityNotFoundException("Отель не найден: " + id);
        }

        hotelRepository.deleteById(id);
    }
}
