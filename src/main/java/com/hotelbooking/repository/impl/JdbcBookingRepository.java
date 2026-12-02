
package com.hotelbooking.repository.impl;

import com.hotelbooking.database.DatabaseConnection;
import com.hotelbooking.exception.DatabaseException;
import com.hotelbooking.model.Booking;
import com.hotelbooking.model.BookingStatus;
import com.hotelbooking.repository.BookingRepository;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class JdbcBookingRepository implements BookingRepository {

    @Override
    public Booking save(Booking booking) {
        String sql = """
                INSERT INTO bookings (
                    room_id, guest_name, guest_phone, guest_email,
                    check_in, check_out, total_price, status
                )
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                RETURNING id
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setLong(1, booking.getRoomId());
            statement.setString(2, booking.getGuestName());
            statement.setString(3, booking.getGuestPhone());
            statement.setString(4, booking.getGuestEmail());
            statement.setObject(5, booking.getCheckIn());
            statement.setObject(6, booking.getCheckOut());
            statement.setBigDecimal(7, booking.getTotalPrice());
            statement.setString(8, booking.getStatus().name());

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    Long id = resultSet.getLong("id");

                    return new Booking(
                            id,
                            booking.getRoomId(),
                            booking.getGuestName(),
                            booking.getGuestPhone(),
                            booking.getGuestEmail(),
                            booking.getCheckIn(),
                            booking.getCheckOut(),
                            booking.getTotalPrice(),
                            booking.getStatus()
                    );
                }
            }

            throw new SQLException("Не удалось получить ID бронирования");

        } catch (SQLException e) {
            throw new DatabaseException("Ошибка при сохранении бронирования", e);
        }
    }

    @Override
    public Optional<Booking> findById(Long id) {
        String sql = "SELECT * FROM bookings WHERE id = ?";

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
            throw new DatabaseException("Ошибка при поиске бронирования", e);
        }
    }

    @Override
    public List<Booking> findAll() {
        String sql = "SELECT * FROM bookings ORDER BY id";

        List<Booking> bookings = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                bookings.add(mapRow(resultSet));
            }

            return bookings;

        } catch (SQLException e) {
            throw new DatabaseException("Ошибка при получении списка бронирований", e);
        }
    }

    @Override
    public List<Booking> findByRoomId(Long roomId) {
        String sql = """
                SELECT * FROM bookings
                WHERE room_id = ?
                ORDER BY check_in
                """;

        List<Booking> bookings = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setLong(1, roomId);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    bookings.add(mapRow(resultSet));
                }
            }

            return bookings;

        } catch (SQLException e) {
            throw new DatabaseException("Ошибка при поиске бронирований номера", e);
        }
    }

    @Override
    public boolean existsOverlappingBooking(
            Long roomId,
            LocalDate checkIn,
            LocalDate checkOut
    ) {
        String sql = """
                SELECT EXISTS (
                    SELECT 1 FROM bookings
                    WHERE room_id = ?
                    AND status = 'CONFIRMED'
                    AND check_in < ?
                    AND check_out > ?
                )
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setLong(1, roomId);
            statement.setObject(2, checkOut);
            statement.setObject(3, checkIn);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getBoolean(1);
                }
            }

            return false;

        } catch (SQLException e) {
            throw new DatabaseException("Ошибка при проверке занятости номера", e);
        }
    }

    @Override
    public boolean update(Booking booking) {
        String sql = """
                UPDATE bookings
                SET guest_name = ?, guest_phone = ?, guest_email = ?,
                    check_in = ?, check_out = ?, total_price = ?, status = ?
                WHERE id = ?
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, booking.getGuestName());
            statement.setString(2, booking.getGuestPhone());
            statement.setString(3, booking.getGuestEmail());
            statement.setObject(4, booking.getCheckIn());
            statement.setObject(5, booking.getCheckOut());
            statement.setBigDecimal(6, booking.getTotalPrice());
            statement.setString(7, booking.getStatus().name());
            statement.setLong(8, booking.getId());

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new DatabaseException("Ошибка при обновлении бронирования", e);
        }
    }

    @Override
    public boolean cancel(Long id) {
        String sql = """
                UPDATE bookings
                SET status = 'CANCELLED'
                WHERE id = ? AND status = 'CONFIRMED'
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setLong(1, id);

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new DatabaseException("Ошибка при отмене бронирования", e);
        }
    }

    @Override
    public boolean deleteById(Long id) {
        String sql = "DELETE FROM bookings WHERE id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setLong(1, id);

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new DatabaseException("Ошибка при удалении бронирования", e);
        }
    }

    // Преобразование строки ResultSet в объект Booking
    private Booking mapRow(ResultSet resultSet) throws SQLException {
        return new Booking(
                resultSet.getLong("id"),
                resultSet.getLong("room_id"),
                resultSet.getString("guest_name"),
                resultSet.getString("guest_phone"),
                resultSet.getString("guest_email"),
                resultSet.getObject("check_in", LocalDate.class),
                resultSet.getObject("check_out", LocalDate.class),
                resultSet.getBigDecimal("total_price"),
                BookingStatus.valueOf(resultSet.getString("status"))
        );
    }
}
