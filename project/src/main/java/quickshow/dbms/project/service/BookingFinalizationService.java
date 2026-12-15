package quickshow.dbms.project.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import quickshow.dbms.project.exception.BookingConflictException;
import quickshow.dbms.project.model.PaymentStatus;
import quickshow.dbms.project.payment.PaymentResult;
import quickshow.dbms.project.repository.BookingRepository;
import quickshow.dbms.project.repository.PaymentRepository;
import quickshow.dbms.project.repository.ShowSeatAllocationRepository;

@Slf4j
@Service
public class BookingFinalizationService {

    private final BookingRepository bookingRepository;
    private final PaymentRepository paymentRepository;
    private final ShowSeatAllocationRepository seatAllocationRepository;

    public BookingFinalizationService(
            BookingRepository bookingRepository,
            PaymentRepository paymentRepository,
            ShowSeatAllocationRepository seatAllocationRepository
    ) {
        this.bookingRepository = bookingRepository;
        this.paymentRepository = paymentRepository;
        this.seatAllocationRepository = seatAllocationRepository;
    }

    // =========================================================
    // CONFIRM
    // =========================================================

    @Transactional
    public void confirm(
            BookingReservation reservation,
            PaymentResult paymentResult
    ) {
        if (paymentResult == null
                || paymentResult.getPaymentStatus() != PaymentStatus.SUCCESS) {
            throw new IllegalArgumentException(
                    "A successful payment result is required"
            );
        }

        // Step 1: PENDING -> CONFIRMED.
        int updatedBookings = bookingRepository.confirmBooking(
                reservation.getBookingId()
        );

        if (updatedBookings != 1) {
            throw new BookingConflictException(
                    "Booking is no longer pending and cannot be confirmed"
            );
        }

        // Step 2: Confirm only seats owned by this booking.
        int confirmedSeats = seatAllocationRepository.confirmReservedSeats(
                reservation.getBookingId()
        );

        if (confirmedSeats != reservation.getTotalSeatCount()) {
            throw new IllegalStateException(
                    "Reserved seat count does not match booking"
            );
        }

        // Step 3: Record successful payment.
        paymentRepository.createPayment(
                reservation.getBookingId(),
                reservation.getPaymentMethod(),
                paymentResult.getTransactionId(),
                reservation.getTotalAmount(),
                PaymentStatus.SUCCESS
        );

        // Step 4: Recalculate available seats.
        int updatedShows = bookingRepository.recalculateAvailableSeats(
                reservation.getShowId()
        );

        if (updatedShows != 1) {
            throw new IllegalStateException(
                    "Unable to update available seats"
            );
        }
    }

    // =========================================================
    // FAIL
    // =========================================================

    @Transactional
    public void fail(
            BookingReservation reservation,
            PaymentResult paymentResult
    ) {
        if (paymentResult == null
                || paymentResult.getPaymentStatus() != PaymentStatus.FAILED) {
            throw new IllegalArgumentException(
                    "A definitive failed payment result is required"
            );
        }

        // Step 1: PENDING -> FAILED.
        int updatedBookings = bookingRepository.failBooking(
                reservation.getBookingId()
        );

        if (updatedBookings != 1) {
            throw new BookingConflictException(
                    "Booking is no longer pending and cannot be failed"
            );
        }

        // Step 2: Release only this booking's reserved seats.
        int releasedSeats = seatAllocationRepository.releaseReservedSeats(
                reservation.getBookingId()
        );

        if (releasedSeats != reservation.getTotalSeatCount()) {
            throw new IllegalStateException(
                    "Reserved seat count does not match booking"
            );
        }

        // Step 3: Record the failed payment result.
        paymentRepository.createPayment(
                reservation.getBookingId(),
                reservation.getPaymentMethod(),
                paymentResult.getTransactionId(),
                reservation.getTotalAmount(),
                paymentResult.getPaymentStatus()
        );

        // Step 4: Recalculate available seats.
        int updatedShows = bookingRepository.recalculateAvailableSeats(
                reservation.getShowId()
        );

        if (updatedShows != 1) {
            throw new IllegalStateException(
                    "Unable to update available seats"
            );
        }
    }

    // =========================================================
    // EXPIRE
    // Called by ReservationExpiryScheduler for bookings that stayed
    // PENDING too long (crash, unknown payment outcome, abandoned).
    // PENDING -> EXPIRED, seats RESERVED -> AVAILABLE.
    // =========================================================

    @Transactional
    public void expire(Integer bookingId) {

        // Step 1: PENDING -> EXPIRED.
        // If another request confirmed or failed this booking in the
        // meantime, 0 rows are updated and there is nothing to do.
        int expiredBookings = bookingRepository.expireBooking(bookingId);

        if (expiredBookings != 1) {
            log.info(
                    "Booking {} is no longer pending, skipping expiry",
                    bookingId
            );
            return;
        }

        // Step 2: Find the show so its available-seat count can be refreshed.
        Integer showId = bookingRepository.findShowIdByBookingId(bookingId);

        if (showId == null) {
            throw new IllegalStateException(
                    "Show not found for booking " + bookingId
            );
        }

        // Step 3: Release only this booking's reserved seats.
        int releasedSeats = seatAllocationRepository.releaseReservedSeats(
                bookingId
        );

        if (releasedSeats == 0) {
            throw new IllegalStateException(
                    "No reserved seats found for expired booking " + bookingId
            );
        }

        // Step 4: Recalculate available seats.
        int updatedShows = bookingRepository.recalculateAvailableSeats(
                showId
        );

        if (updatedShows != 1) {
            throw new IllegalStateException(
                    "Unable to update available seats"
            );
        }

        log.info(
                "Expired booking {} and released {} seats",
                bookingId,
                releasedSeats
        );
    }
}