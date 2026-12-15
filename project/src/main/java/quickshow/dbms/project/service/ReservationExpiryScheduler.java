package quickshow.dbms.project.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import quickshow.dbms.project.repository.BookingRepository;

import java.time.Duration;
import java.util.List;

@Slf4j
@Component
public class ReservationExpiryScheduler {

    // A PENDING booking older than this is considered abandoned.
    // Keep it much longer than your payment gateway timeout.
    private static final Duration RESERVATION_TIMEOUT = Duration.ofMinutes(10);

    private final BookingRepository bookingRepository;
    private final BookingFinalizationService finalizationService;

    public ReservationExpiryScheduler(
            BookingRepository bookingRepository,
            BookingFinalizationService finalizationService
    ) {
        this.bookingRepository = bookingRepository;
        this.finalizationService = finalizationService;
    }

    @Scheduled(fixedDelay = 60_000)
    public void releaseExpiredReservations() {

        List<Integer> expiredBookingIds =
                bookingRepository.findPendingBookingsOlderThan(
                        RESERVATION_TIMEOUT
                );

        for (Integer bookingId : expiredBookingIds) {

            try {
                // PENDING -> EXPIRED, release seats, recount
                finalizationService.expire(bookingId);

            } catch (RuntimeException e) {
                // One bad booking must not stop the others.
                log.error("Failed to expire booking {}", bookingId, e);
            }
        }
    }
}
 