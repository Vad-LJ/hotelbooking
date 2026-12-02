
package com.hotelbooking.repository;

import com.hotelbooking.model.Room;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.math.BigDecimal;
import java.util.List;

public interface RoomJpaRepository extends JpaRepository<Room, Long> {

    List<Room> findByHotelId(Long hotelId);

    @Query("""
            SELECT r
            FROM Room r
            JOIN Hotel h ON r.hotelId = h.id
            WHERE LOWER(h.city) = LOWER(:city)
              AND r.capacity >= :guests
              AND r.pricePerNight >= :minPrice
              AND r.pricePerNight <= :maxPrice
              AND NOT EXISTS (
                  SELECT b.id
                  FROM Booking b
                  WHERE b.roomId = r.id
                    AND b.status = com.hotelbooking.model.BookingStatus.CONFIRMED
                    AND b.checkIn < :checkOut
                    AND b.checkOut > :checkIn
              )
            """)
    List<Room> searchAvailableRooms(
            @Param("city") String city,
            @Param("checkIn") LocalDate checkIn,
            @Param("checkOut") LocalDate checkOut,
            @Param("minPrice") BigDecimal minPrice,
            @Param("maxPrice") BigDecimal maxPrice,
            @Param("guests") int guests
    );
}
