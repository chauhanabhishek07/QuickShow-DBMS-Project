package quickshow.dbms.project.repository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Repository
public class ShowSeatAllocationRepository {

    private final JdbcTemplate jdbcTemplate;

    public ShowSeatAllocationRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // AVAILABLE -> RESERVED
    public int reserveSeats(
            Integer showId,
            Integer screenId,
            List<Integer> seatIds,
            Integer bookingId
    ) {
        if (seatIds == null || seatIds.isEmpty()) {
            return 0;
        }

        String placeholders = String.join(
                ", ",
                Collections.nCopies(seatIds.size(), "?")
        );

        String sql = """
            UPDATE ShowSeatAllocates
            SET Status = 'RESERVED',
                ReservedByBookingID = ?
            WHERE ShowID = ?
              AND ScreenID = ?
              AND SeatID IN (%s)
              AND Status = 'AVAILABLE'
              AND ReservedByBookingID IS NULL
            """.formatted(placeholders);

        List<Object> parameters = new ArrayList<>();
        parameters.add(bookingId);
        parameters.add(showId);
        parameters.add(screenId);
        parameters.addAll(seatIds);

        return jdbcTemplate.update(sql, parameters.toArray());
    }


    // =========================================================
    // CONFIRM RESERVED SEATS
    // RESERVED -> BOOKED
    // =========================================================

    public int confirmReservedSeats(Integer bookingId) {

        String sql = """
                UPDATE ShowSeatAllocates s
                JOIN BookedSeats b
                  ON b.ShowID = s.ShowID
                 AND b.ScreenID = s.ScreenID
                 AND b.SeatID = s.SeatID
                SET s.Status = 'BOOKED'
                WHERE b.BookingID = ?
                  AND s.Status = 'RESERVED'
                """;

        return jdbcTemplate.update(sql, bookingId);
    }

    // =========================================================
    // RELEASE RESERVED SEATS
    // RESERVED -> AVAILABLE
    // =========================================================

    public int releaseReservedSeats(Integer bookingId) {

        String sql = """
                UPDATE ShowSeatAllocates s
                JOIN BookedSeats b
                  ON b.ShowID = s.ShowID
                 AND b.ScreenID = s.ScreenID
                 AND b.SeatID = s.SeatID
                SET s.Status = 'AVAILABLE'
                WHERE b.BookingID = ?
                  AND s.Status = 'RESERVED'
                """;

        return jdbcTemplate.update(sql, bookingId);
    }

    // =========================================================
    // CREATE ALLOCATIONS FOR A SHOW
    // =========================================================

    public int createAllocationsForShow(
            Integer showId,
            Integer screenId
    ) {
        String sql = """
                INSERT INTO ShowSeatAllocates (
                    ShowID,
                    ScreenID,
                    SeatID,
                    Status
                )
                SELECT
                    ?,
                    ScreenID,
                    SeatID,
                    'AVAILABLE'
                FROM Seat
                WHERE ScreenID = ?
                """;

        return jdbcTemplate.update(sql, showId, screenId);
    }

    // =========================================================
    // COUNT AVAILABLE SEATS
    // =========================================================

    public Integer countAvailableSeats(Integer showId) {

        String sql = """
                SELECT COUNT(*)
                FROM ShowSeatAllocates
                WHERE ShowID = ?
                  AND Status = 'AVAILABLE'
                """;

        Integer count = jdbcTemplate.queryForObject(
                sql,
                Integer.class,
                showId
        );

        return count == null ? 0 : count;
    }

    // =========================================================
    // DELETE ALLOCATIONS FOR A SHOW
    // =========================================================

    public int deleteAllocationsForShow(Integer showId) {

        String sql = """
                DELETE FROM ShowSeatAllocates
                WHERE ShowID = ?
                """;

        return jdbcTemplate.update(sql, showId);
    }
}