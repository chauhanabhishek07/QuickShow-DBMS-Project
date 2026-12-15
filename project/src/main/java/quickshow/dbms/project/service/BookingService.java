package quickshow.dbms.project.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import quickshow.dbms.project.dto.BookingCheckoutRequestDTO;
import quickshow.dbms.project.dto.BookingDetailsDTO;
import quickshow.dbms.project.dto.MovieBookingSummaryDTO;
import quickshow.dbms.project.dto.PaymentSummaryDTO;
import quickshow.dbms.project.dto.ScreenSummaryDTO;
import quickshow.dbms.project.dto.SelectedSeatDTO;
import quickshow.dbms.project.dto.ShowSummaryDTO;
import quickshow.dbms.project.dto.TheatreSummaryDTO;
import quickshow.dbms.project.exception.BookingConflictException;
import quickshow.dbms.project.exception.ResourceNotFoundException;
import quickshow.dbms.project.model.Booking;
import quickshow.dbms.project.model.BookingStatus;
import quickshow.dbms.project.model.PaymentMethod;
import quickshow.dbms.project.model.PaymentStatus;
import quickshow.dbms.project.payment.PaymentGateway;
import quickshow.dbms.project.payment.PaymentResult;
import quickshow.dbms.project.repository.BookedSeatsRepository;
import quickshow.dbms.project.repository.BookingRepository;
import quickshow.dbms.project.repository.PaymentRepository;
import quickshow.dbms.project.repository.ShowSeatAllocationRepository;
import quickshow.dbms.project.repository.data.BookingDetailsData;
import quickshow.dbms.project.repository.data.CheckoutShowData;
import quickshow.dbms.project.repository.data.PaymentData;
import quickshow.dbms.project.repository.data.SelectedSeatData;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
@Slf4j
@Service
public class BookingService {

    private final BookingRepository bookingRepository;
    private final BookingFinalizationService finalizationService;
    private final PaymentGateway paymentGateway;
    private final PaymentRepository paymentRepository;
    private final BookedSeatsRepository bookedSeatsRepository;
    private final BookingSeatLockService seatLockService;
    private final ShowSeatAllocationRepository seatAllocationRepository;

    public BookingService(
            BookingRepository bookingRepository,
            BookingReservationService reservationService,
            BookingFinalizationService finalizationService,
            PaymentGateway paymentGateway,
            PaymentRepository paymentRepository,
            BookedSeatsRepository bookedSeatsRepository,
            BookingSeatLockService seatLockService,
            ShowSeatAllocationRepository seatAllocationRepository
    ) {
        this.bookingRepository = bookingRepository;
        this.finalizationService = finalizationService;
        this.paymentGateway = paymentGateway;
        this.paymentRepository = paymentRepository;
        this.bookedSeatsRepository = bookedSeatsRepository;
        this.seatLockService = seatLockService;
        this.seatAllocationRepository = seatAllocationRepository;
    }

    // =========================================================
    // CHECKOUT
    // =========================================================


    public BookingDetailsDTO checkout(
            BookingCheckoutRequestDTO request,
            Integer customerId
    ) {

        // Transaction 1: reserve seats and create a PENDING booking.
        BookingReservation reservation =
                seatLockService.reserveWithLocks(request, customerId);
        log.info("lock held");

        PaymentResult paymentResult;
        try {
            paymentResult = paymentGateway.processPayment(
                    reservation.getTotalAmount(),
                    reservation.getPaymentMethod()
            );
        } catch (RuntimeException gatewayError) {
            log.error("Gateway error for booking {}",
                    reservation.getBookingId(), gatewayError);
            throw new IllegalStateException(
                    "Payment outcome unknown", gatewayError
            );
        }
        log.info("payment processing");

        if (paymentResult == null
                || paymentResult.getPaymentStatus() == null) {
            throw new IllegalStateException(
                    "Payment outcome is unknown. Booking requires reconciliation."
            );
        }

        PaymentStatus status = paymentResult.getPaymentStatus();

        if (status == PaymentStatus.SUCCESS) {
            finalizationService.confirm(reservation, paymentResult);

            return getBookingDetails(
                    reservation.getBookingId(),
                    customerId
            );
        }

        if (status == PaymentStatus.FAILED) {
            // This transactional method commits before it returns.
            finalizationService.fail(reservation, paymentResult);

            // Report failure only after the database operation succeeds.
            throw new BookingConflictException("Payment failed");
        }

// Do not release seats when the payment outcome is uncertain.
        throw new IllegalStateException(
                "Payment is not conclusively successful or failed. "
                        + "Booking requires reconciliation."
        );
    }


    // =========================================================
    // GET BOOKING DETAILS
    // =========================================================

    public BookingDetailsDTO getBookingDetails(
            Integer bookingId,
            Integer customerId
    ){

        if (bookingId == null) {

            throw new IllegalArgumentException(
                    "Booking ID cannot be null"
            );
        }

        BookingDetailsData booking =
                bookingRepository.findBookingDetails(
                        bookingId,
                        customerId
                );

        if (booking == null) {

            throw new ResourceNotFoundException(
                    "Booking not found"
            );
        }

        List<SelectedSeatData> seatData =
                bookedSeatsRepository.findSeatsByBookingId(
                        bookingId
                );

        List<SelectedSeatDTO> seats =
                new ArrayList<>();

        for (SelectedSeatData seat :
                seatData) {

            seats.add(
                    new SelectedSeatDTO(
                            seat.getSeatId(),
                            seat.getRowNo(),
                            seat.getSeatNo()
                    )
            );
        }


        PaymentData payment =
                paymentRepository.findPaymentByBookingId(
                        bookingId
                );

        PaymentSummaryDTO paymentDTO = null;

        if (payment != null) {

            paymentDTO =
                    new PaymentSummaryDTO(
                            payment.getPaymentId(),
                            payment.getPaymentMethod(),
                            payment.getPaymentAmount(),
                            payment.getPaymentStatus()
                    );
        }


        ShowSummaryDTO show =
                new ShowSummaryDTO(
                        booking.getShowId(),
                        booking.getShowDate(),
                        booking.getShowTime()
                );

        MovieBookingSummaryDTO movie =
                new MovieBookingSummaryDTO(
                        booking.getMovieId(),
                        booking.getMovieTitle()
                );

        TheatreSummaryDTO theatre =
                new TheatreSummaryDTO(
                        booking.getTheatreId(),
                        booking.getTheatreName(),
                        booking.getCity()
                );

        ScreenSummaryDTO screen =
                new ScreenSummaryDTO(
                        booking.getScreenId(),
                        booking.getScreenName(),
                        booking.getScreenType()
                );


        return new BookingDetailsDTO(
                booking.getBookingId(),
                show,
                movie,
                theatre,
                screen,
                seats,
                booking.getTotalSeatCount(),
                booking.getTotalAmount(),
                booking.getBookingStatus(),
                paymentDTO
        );
    }


    // =========================================================
    // VALIDATE REQUEST
    // =========================================================

    private void validateRequest(
            BookingCheckoutRequestDTO request
    ) {

        if (request == null) {
            throw new IllegalArgumentException(
                    "Request cannot be null"
            );
        }
        if (request.getShowId() == null) {
            throw new IllegalArgumentException(
                    "Show ID cannot be null"
            );
        }
        if (request.getSeatIds() == null
                || request.getSeatIds().isEmpty()) {

            throw new IllegalArgumentException(
                    "At least one seat must be selected"
            );
        }
        if (request.getPaymentMethod() == null
                || request.getPaymentMethod().isBlank()) {

            throw new IllegalArgumentException(
                    "Payment method cannot be empty"
            );
        }

        for (Integer seatId :
                request.getSeatIds()) {

            if (seatId == null || seatId <= 0) {

                throw new IllegalArgumentException(
                        "Invalid seat ID"
                );
            }
        }
    }


    // =========================================================
    // PAYMENT METHOD
    // =========================================================

    private PaymentMethod parsePaymentMethod(
            String value
    ) {

        try {

            return PaymentMethod.valueOf(
                    value.toUpperCase()
            );

        } catch (IllegalArgumentException e) {

            throw new IllegalArgumentException(
                    "Invalid payment method: " + value
            );
        }
    }

    public List<BookingDetailsDTO> getAllBookingsDetails(Integer userId) {

        List<BookingDetailsData> bookings =
                bookingRepository.findAllBookingsDetails(userId);

        if (bookings.isEmpty()) {
            throw new ResourceNotFoundException(
                    "No bookings found for user: " + userId
            );
        }

        List<BookingDetailsDTO> result = new ArrayList<>();

        for (BookingDetailsData booking : bookings) {

            Integer bookingId = booking.getBookingId();

            // -------------------------
            // Seats
            // -------------------------

            List<SelectedSeatData> seatData =
                    bookedSeatsRepository.findSeatsByBookingId(
                            bookingId
                    );

            List<SelectedSeatDTO> seats = new ArrayList<>();

            for (SelectedSeatData seat : seatData) {

                seats.add(
                        new SelectedSeatDTO(
                                seat.getSeatId(),
                                seat.getRowNo(),
                                seat.getSeatNo()
                        )
                );
            }

            // -------------------------
            // Payment
            // -------------------------

            PaymentData payment =
                    paymentRepository.findPaymentByBookingId(
                            bookingId
                    );

            PaymentSummaryDTO paymentDTO = null;

            if (payment != null) {

                paymentDTO =
                        new PaymentSummaryDTO(
                                payment.getPaymentId(),
                                payment.getPaymentMethod(),
                                payment.getPaymentAmount(),
                                payment.getPaymentStatus()
                        );
            }

            // -------------------------
            // Show
            // -------------------------

            ShowSummaryDTO show =
                    new ShowSummaryDTO(
                            booking.getShowId(),
                            booking.getShowDate(),
                            booking.getShowTime()
                    );

            // -------------------------
            // Movie
            // -------------------------

            MovieBookingSummaryDTO movie =
                    new MovieBookingSummaryDTO(
                            booking.getMovieId(),
                            booking.getMovieTitle()
                    );

            // -------------------------
            // Theatre
            // -------------------------

            TheatreSummaryDTO theatre =
                    new TheatreSummaryDTO(
                            booking.getTheatreId(),
                            booking.getTheatreName(),
                            booking.getCity()
                    );

            // -------------------------
            // Screen
            // -------------------------

            ScreenSummaryDTO screen =
                    new ScreenSummaryDTO(
                            booking.getScreenId(),
                            booking.getScreenName(),
                            booking.getScreenType()
                    );

            // -------------------------
            // Final Booking DTO
            // -------------------------

            BookingDetailsDTO bookingDTO =
                    new BookingDetailsDTO(
                            booking.getBookingId(),
                            show,
                            movie,
                            theatre,
                            screen,
                            seats,
                            booking.getTotalSeatCount(),
                            booking.getTotalAmount(),
                            booking.getBookingStatus(),
                            paymentDTO
                    );

            result.add(bookingDTO);
        }

        return result;
    }

    @Transactional
    public void cancelBooking(
            Integer bookingId,
            Integer customerId
    ) {

        Booking booking =
                bookingRepository.findBookingForCancellation(
                        bookingId,
                        customerId
                );

        if (booking == null) {
            throw new ResourceNotFoundException(
                    "Booking not found"
            );
        }


        if (booking.getBookingStatus()
                != BookingStatus.CONFIRMED) {

            throw new IllegalStateException(
                    "Only confirmed bookings can be cancelled"
            );
        }


        // =====================================================
        // 1. GET SHOW ID
        // =====================================================

        Integer showId =
                bookingRepository.findShowIdByBookingId(
                        bookingId
                );
        if (showId == null) {
            throw new IllegalStateException(
                    "Show not found for booking"
            );
        }


        // =====================================================
        // 2. RELEASE SEATS
        // =====================================================

        int releasedSeats =
                seatAllocationRepository.releaseBookedSeats(
                        bookingId
                );
        if (releasedSeats == 0) {
            throw new IllegalStateException(
                    "No booked seats found for this booking"
            );
        }


        // =====================================================
        // 3. RECALCULATE AVAILABLE SEATS
        // =====================================================

        int updatedRows =
                bookingRepository.recalculateAvailableSeats(
                        showId
                );
        if (updatedRows != 1) {
            throw new IllegalStateException(
                    "Unable to update available seats"
            );
        }


        // =====================================================
        // 4. CANCEL BOOKING
        // =====================================================

        int cancelled =
                bookingRepository.cancelBooking(
                        bookingId
                );

        if (cancelled != 1) {

            throw new IllegalStateException(
                    "Unable to cancel booking"
            );
        }
    }
}