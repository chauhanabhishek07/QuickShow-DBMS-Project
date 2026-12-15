package quickshow.dbms.project.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import quickshow.dbms.project.dto.BookingCheckoutRequestDTO;
import quickshow.dbms.project.exception.BookingConflictException;
import quickshow.dbms.project.exception.ResourceNotFoundException;
import quickshow.dbms.project.model.PaymentMethod;
import quickshow.dbms.project.repository.BookedSeatsRepository;
import quickshow.dbms.project.repository.BookingRepository;
import quickshow.dbms.project.repository.ShowSeatAllocationRepository;
import quickshow.dbms.project.repository.data.CheckoutShowData;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Slf4j
@Service
public class BookingReservationService {

    private final BookingRepository bookingRepository;
    private final BookedSeatsRepository bookedSeatsRepository;
    private final ShowSeatAllocationRepository seatAllocationRepository;

    public BookingReservationService(
            BookingRepository bookingRepository,
            BookedSeatsRepository bookedSeatsRepository,
            ShowSeatAllocationRepository seatAllocationRepository
    ) {
        this.bookingRepository = bookingRepository;
        this.bookedSeatsRepository = bookedSeatsRepository;
        this.seatAllocationRepository = seatAllocationRepository;
    }

    @Transactional
    public BookingReservation reserve(
            BookingCheckoutRequestDTO request,
            Integer customerId
    ) {
        validateRequest(request);

        if (!bookingRepository.customerExists(customerId)) {
            throw new ResourceNotFoundException("Customer not found");
        }

        CheckoutShowData show =
                bookingRepository.findShowForCheckout(request.getShowId());

        if (show == null) {
            throw new ResourceNotFoundException("Show not found");
        }

        if (!"SCHEDULED".equals(show.getShowStatus())) {
            throw new BookingConflictException(
                    "This show is not available for booking"
            );
        }

        List<Integer> seatIds = request.getSeatIds();
        Set<Integer> uniqueSeatIds = new HashSet<>(seatIds);

        if (uniqueSeatIds.size() != seatIds.size()) {
            throw new IllegalArgumentException(
                    "Duplicate seat IDs are not allowed"
            );
        }

        int requestedSeatCount = seatIds.size();


        for(int x:seatIds){
            log.info("seat id"+x);
        }

        log.info("show id: "+ request.getShowId()+" seat count " + show.getAvailableSeats());

        if (requestedSeatCount > show.getAvailableSeats()) {
            throw new BookingConflictException(
                    "Not enough seats available"
            );
        }

        PaymentMethod paymentMethod = parsePaymentMethod(
                request.getPaymentMethod()
        );

        long totalAmount = show.getTicketPrice() * requestedSeatCount;

        // Create PENDING booking first to obtain its generated ID.
        Integer bookingId = bookingRepository.createBooking(
                customerId,
                totalAmount,
                requestedSeatCount
        );

        // Claim only AVAILABLE seats and assign them to this booking.
        int reservedCount = seatAllocationRepository.reserveSeats(
                request.getShowId(),
                show.getScreenId(),
                seatIds,
                bookingId
        );

        if (reservedCount != requestedSeatCount) {
            throw new BookingConflictException(
                    "One or more selected seats are no longer available"
            );
        }

        bookedSeatsRepository.createBookedSeats(
                bookingId,
                request.getShowId(),
                show.getScreenId(),
                seatIds
        );

        int updatedRows = bookingRepository.recalculateAvailableSeats(
                request.getShowId()
        );

        if (updatedRows != 1) {
            throw new IllegalStateException(
                    "Unable to update available seats"
            );
        }

        return new BookingReservation(
                bookingId,
                request.getShowId(),
                show.getScreenId(),
                totalAmount,
                requestedSeatCount,
                paymentMethod
        );
    }

    private void validateRequest(BookingCheckoutRequestDTO request) {
        if (request == null) {
            throw new IllegalArgumentException("Request cannot be null");
        }

        if (request.getShowId() == null) {
            throw new IllegalArgumentException("Show ID cannot be null");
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

        for (Integer seatId : request.getSeatIds()) {
            if (seatId == null || seatId <= 0) {
                throw new IllegalArgumentException("Invalid seat ID");
            }
        }
    }

    private PaymentMethod parsePaymentMethod(String value) {
        try {
            return PaymentMethod.valueOf(value.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(
                    "Invalid payment method: " + value
            );
        }
    }
}