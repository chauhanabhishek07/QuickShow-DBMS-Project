package quickshow.dbms.project.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import quickshow.dbms.project.exception.BookingConflictException;
import quickshow.dbms.project.model.PaymentStatus;
import quickshow.dbms.project.payment.PaymentResult;
import quickshow.dbms.project.repository.BookingRepository;
import quickshow.dbms.project.repository.PaymentRepository;
import quickshow.dbms.project.repository.ShowSeatAllocationRepository;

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
}