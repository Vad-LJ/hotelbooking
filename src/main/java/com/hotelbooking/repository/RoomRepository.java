
package com.hotelbooking.repository;

import com.hotelbooking.model.Room;
import com.hotelbooking.model.SearchCriteria;

import java.util.List;
import java.util.Optional;

public interface RoomRepository {

    // Сохранение нового номера
    Room save(Room room);

    // Поиск номера по ID
    Optional<Room> findById(Long id);

    // Получение всех номеров
    List<Room> findAll();

    // Получение номеров конкретного отеля
    List<Room> findByHotelId(Long hotelId);

    // Обновление информации о номере
    boolean update(Room room);

    // Удаление номера
    boolean deleteById(Long id);

    List<Room> searchAvailableRooms(SearchCriteria criteria);
}
