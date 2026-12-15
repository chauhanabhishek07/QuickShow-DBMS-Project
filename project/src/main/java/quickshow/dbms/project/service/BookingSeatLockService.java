
package quickshow.dbms.project.service;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.concurrent.TimeUnit;

import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.stereotype.Service;

import quickshow.dbms.project.dto.BookingCheckoutRequestDTO;
import quickshow.dbms.project.exception.BookingConflictException;

@Slf4j
@Service
public class BookingSeatLockService {

    private final RedissonClient redissonClient;
    private final BookingReservationService reservationService;

    public BookingSeatLockService(
            RedissonClient redissonClient,
            BookingReservationService reservationService
    ) {
        this.redissonClient = redissonClient;
        this.reservationService = reservationService;
    }

    public BookingReservation reserveWithLocks(
            BookingCheckoutRequestDTO request,
            Integer customerId
    ) {
        if (request == null
                || request.getShowId() == null
                || request.getSeatIds() == null
                || request.getSeatIds().isEmpty()) {
            throw new IllegalArgumentException(
                    "Show and seats are required"
            );
        }

        List<Integer> seatIds = request.getSeatIds();
        log.info("got the seat ids");
        if (seatIds.stream().anyMatch(
                id -> id == null || id <= 0)) {
            throw new IllegalArgumentException("Invalid seat ID");
        }

        if (new HashSet<>(seatIds).size() != seatIds.size()) {
            throw new IllegalArgumentException(
                    "Duplicate seat IDs are not allowed"
            );
        }

        // Every request acquires locks in the same order.
        List<Integer> orderedSeatIds = seatIds.stream()
                .sorted()
                .toList();

        List<RLock> acquiredLocks = new ArrayList<>();
        log.info("trying to held lock");
        try {
            for (Integer seatId : orderedSeatIds) {
                String lockKey = "lock:show:"
                        + request.getShowId()
                        + ":seat:"
                        + seatId;

                RLock lock = redissonClient.getLock(lockKey);

                // No explicit lease: Redisson's watchdog renews
                // the lock while this client remains alive.
                boolean acquired = lock.tryLock(
                        5,
                        TimeUnit.SECONDS
                );

                if (!acquired) {
                    throw new BookingConflictException(
                            "Seats are busy. Please try again."
                    );
                }

                log.info("got the lock");
                acquiredLocks.add(lock);
            }

            // This is a call to a separate Spring bean.
            // Its @Transactional method begins after locks are acquired.
            return reservationService.reserve(request, customerId);

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();

            throw new IllegalStateException(
                    "Interrupted while waiting for seat locks",
                    e
            );

        } finally {
            // Release in reverse acquisition order.
            for (int i = acquiredLocks.size() - 1; i >= 0; i--) {
                RLock lock = acquiredLocks.get(i);

                if (lock.isHeldByCurrentThread()) {
                    lock.unlock();
                }
            }
        }
    }
}

