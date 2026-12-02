
package com.hotelbooking.repository.impl;

import com.hotelbooking.database.DatabaseConnection;
import com.hotelbooking.exception.DatabaseException;
import com.hotelbooking.model.Room;
import com.hotelbooking.model.RoomType;
import com.hotelbooking.repository.RoomRepository;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.hotelbooking.model.SearchCriteria;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class JdbcRoomRepository implements RoomRepository {

    @Override
    public Room save(Room room) {
        String sql = """
                INSERT INTO rooms (hotel_id, room_number, capacity, price_per_night, room_type)
                VALUES (?, ?, ?, ?, ?)
                RETURNING id
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setLong(1, room.getHotelId());
            statement.setString(2, room.getRoomNumber());
            statement.setInt(3, room.getCapacity());
            statement.setBigDecimal(4, room.getPricePerNight());
            statement.setString(5, room.getRoomType().name());

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    Long id = resultSet.getLong("id");

                    return new Room(
                            id,
                            room.getHotelId(),
                            room.getRoomNumber(),
                            room.getCapacity(),
                            room.getPricePerNight(),
                            room.getRoomType()
                    );
                }
            }

            throw new SQLException("Не удалось получить ID созданного номера");

        } catch (SQLException e) {
            throw new DatabaseException("Ошибка при сохранении номера", e);
        }
    }

    @Override
    public Optional<Room> findById(Long id) {
        String sql = "SELECT * FROM rooms WHERE id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setLong(1, id);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(mapRow(resultSet));
                }
            }

            return Optional.empty();

        } catch (SQLException e) {
            throw new DatabaseException("Ошибка при поиске номера", e);
        }
    }

    @Override
    public List<Room> searchAvailableRooms(SearchCriteria criteria) {

        StringBuilder sql = new StringBuilder("""
            SELECT r.*
            FROM rooms r
            JOIN hotels h ON r.hotel_id = h.id
            WHERE LOWER(h.city) = LOWER(?)
              AND r.capacity >= ?
              AND NOT EXISTS (
                  SELECT 1
                  FROM bookings b
                  WHERE b.room_id = r.id
                    AND b.status = 'CONFIRMED'
                    AND b.check_in < ?
                    AND b.check_out > ?
              )
            """);

        List<Object> parameters = new ArrayList<>();

        parameters.add(criteria.getCity());
        parameters.add(criteria.getGuests());
        parameters.add(criteria.getCheckOut());
        parameters.add(criteria.getCheckIn());

        if (criteria.getMinPrice() != null) {
            sql.append(" AND r.price_per_night >= ?");
            parameters.add(criteria.getMinPrice());
        }

        if (criteria.getMaxPrice() != null) {
            sql.append(" AND r.price_per_night <= ?");
            parameters.add(criteria.getMaxPrice());
        }

        List<Room> rooms = new ArrayList<>();

        try (var connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql.toString())) {

            for (int i = 0; i < parameters.size(); i++) {
                statement.setObject(i + 1, parameters.get(i));
            }

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    rooms.add(mapRow(resultSet));
                }
            }

            return rooms;

        } catch (SQLException e) {
            throw new DatabaseException("Ошибка поиска свободных номеров", e);
        }
    }

    @Override
    public List<Room> findAll() {
        String sql = "SELECT * FROM rooms ORDER BY id";

        List<Room> rooms = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                rooms.add(mapRow(resultSet));
            }

            return rooms;

        } catch (SQLException e) {
            throw new DatabaseException("Ошибка при получении списка номеров", e);
        }
    }

    @Override
    public List<Room> findByHotelId(Long hotelId) {
        String sql = "SELECT * FROM rooms WHERE hotel_id = ? ORDER BY room_number";

        List<Room> rooms = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setLong(1, hotelId);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    rooms.add(mapRow(resultSet));
                }
            }

            return rooms;

        } catch (SQLException e) {
            throw new DatabaseException("Ошибка при поиске номеров отеля", e);
        }
    }

    @Override
    public boolean update(Room room) {
        String sql = """
                UPDATE rooms
                SET room_number = ?, capacity = ?, price_per_night = ?, room_type = ?
                WHERE id = ?
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, room.getRoomNumber());
            statement.setInt(2, room.getCapacity());
            statement.setBigDecimal(3, room.getPricePerNight());
            statement.setString(4, room.getRoomType().name());
            statement.setLong(5, room.getId());

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new DatabaseException("Ошибка при обновлении номера", e);
        }
    }

    @Override
    public boolean deleteById(Long id) {
        String sql = "DELETE FROM rooms WHERE id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setLong(1, id);

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new DatabaseException("Ошибка при удалении номера", e);
        }
    }

    // Преобразование строки ResultSet в объект Room
    private Room mapRow(ResultSet resultSet) throws SQLException {
        return new Room(
                resultSet.getLong("id"),
                resultSet.getLong("hotel_id"),
                resultSet.getString("room_number"),
                resultSet.getInt("capacity"),
                resultSet.getBigDecimal("price_per_night"),
                RoomType.valueOf(resultSet.getString("room_type"))
        );
    }
}
