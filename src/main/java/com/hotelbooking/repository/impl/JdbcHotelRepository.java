
package com.hotelbooking.repository.impl;

import com.hotelbooking.database.DatabaseConnection;
import com.hotelbooking.exception.DatabaseException;
import com.hotelbooking.model.Hotel;
import com.hotelbooking.repository.HotelRepository;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class JdbcHotelRepository implements HotelRepository {

    @Override
    public Hotel save(Hotel hotel) {
        String sql = """
                INSERT INTO hotels (name, description, address, city, star_rating)
                VALUES (?, ?, ?, ?, ?)
                RETURNING id
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, hotel.getName());
            statement.setString(2, hotel.getDescription());
            statement.setString(3, hotel.getAddress());
            statement.setString(4, hotel.getCity());
            statement.setInt(5, hotel.getStarRating());

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    Long id = resultSet.getLong("id");

                    return new Hotel(
                            id,
                            hotel.getName(),
                            hotel.getDescription(),
                            hotel.getAddress(),
                            hotel.getCity(),
                            hotel.getStarRating()
                    );
                }
            }

            throw new SQLException("Не удалось получить ID созданного отеля");

        } catch (SQLException e) {
            throw new DatabaseException("Ошибка при сохранении отеля", e);
        }
    }

    @Override
    public Optional<Hotel> findById(Long id) {
        String sql = "SELECT * FROM hotels WHERE id = ?";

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
            throw new DatabaseException("Ошибка при поиске отеля", e);
        }
    }

    @Override
    public List<Hotel> findAll() {
        String sql = "SELECT * FROM hotels ORDER BY id";

        List<Hotel> hotels = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                hotels.add(mapRow(resultSet));
            }

            return hotels;

        } catch (SQLException e) {
            throw new DatabaseException("Ошибка при получении списка отелей", e);
        }
    }

    @Override
    public boolean update(Hotel hotel) {
        String sql = """
                UPDATE hotels
                SET name = ?, description = ?, address = ?, city = ?, star_rating = ?
                WHERE id = ?
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, hotel.getName());
            statement.setString(2, hotel.getDescription());
            statement.setString(3, hotel.getAddress());
            statement.setString(4, hotel.getCity());
            statement.setInt(5, hotel.getStarRating());
            statement.setLong(6, hotel.getId());

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new DatabaseException("Ошибка при обновлении отеля", e);
        }
    }

    @Override
    public boolean deleteById(Long id) {
        String sql = "DELETE FROM hotels WHERE id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setLong(1, id);

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new DatabaseException("Ошибка при удалении отеля", e);
        }
    }

    // Преобразование строки ResultSet в объект Hotel
    private Hotel mapRow(ResultSet resultSet) throws SQLException {
        return new Hotel(
                resultSet.getLong("id"),
                resultSet.getString("name"),
                resultSet.getString("description"),
                resultSet.getString("address"),
                resultSet.getString("city"),
                resultSet.getInt("star_rating")
        );
    }
}
