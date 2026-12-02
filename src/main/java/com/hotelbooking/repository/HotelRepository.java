
package com.hotelbooking.repository;

import com.hotelbooking.model.Hotel;

import java.util.List;
import java.util.Optional;

public interface HotelRepository {

    // Сохранение нового отеля
    Hotel save(Hotel hotel);

    // Поиск отеля по ID
    Optional<Hotel> findById(Long id);

    // Получение всех отелей
    List<Hotel> findAll();

    // Обновление информации об отеле
    boolean update(Hotel hotel);

    // Удаление отеля по ID
    boolean deleteById(Long id);
}
