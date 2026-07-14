package com.jsp.book.service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;

import com.jsp.book.dto.UserDto;
import com.jsp.book.entity.BookedTicket;

/**
 * In-memory implementation of RedisService.
 * Replaces Redis with ConcurrentHashMap + TTL scheduling so the application
 * can run locally without a Redis server installation.
 */
@Service
@Primary
public class InMemoryRedisServiceImpl implements RedisService {

    private static final long USER_DTO_TTL_MS  = 15 * 60 * 1000L;  // 15 minutes
    private static final long OTP_TTL_MS        =  2 * 60 * 1000L;  //  2 minutes
    private static final long TICKET_TTL_MS     = 15 * 60 * 1000L;  // 15 minutes

    private static final String USER_DTO_KEY = "dto-";
    private static final String OTP_KEY      = "otp-";

    private final Map<String, Object> store = new ConcurrentHashMap<>();
    private final ScheduledExecutorService scheduler =
            Executors.newScheduledThreadPool(1);

    /* ---------- Save ---------- */

    @Override
    public void saveUserDto(String email, UserDto userDto) {
        String key = USER_DTO_KEY + email;
        store.put(key, userDto);
        scheduleEviction(key, USER_DTO_TTL_MS);
    }

    @Override
    public void saveOtp(String email, int otp) {
        String key = OTP_KEY + email;
        store.put(key, otp);
        scheduleEviction(key, OTP_TTL_MS);
    }

    @Override
    public void saveTicket(String orderId, BookedTicket ticket) {
        store.put(orderId, ticket);
        scheduleEviction(orderId, TICKET_TTL_MS);
    }

    /* ---------- Get ---------- */

    @Override
    public UserDto getUserDto(String email) {
        Object value = store.get(USER_DTO_KEY + email);
        return (value instanceof UserDto dto) ? dto : null;
    }

    @Override
    public int getOtp(String email) {
        Object value = store.get(OTP_KEY + email);
        return (value instanceof Integer otp) ? otp : 0;
    }

    @Override
    public BookedTicket getTicket(String orderId) {
        Object value = store.get(orderId);
        return (value instanceof BookedTicket ticket) ? ticket : null;
    }

    /* ---------- Seat Locking ---------- */

    @Override
    public synchronized boolean lockSeat(Long showId, Long seatId, String lockOwner) {
        String key = "seatlock-" + showId + "-" + seatId;
        Object existingOwner = store.get(key);
        if (existingOwner != null && !existingOwner.equals(lockOwner)) {
            return false; // Currently locked by another user
        }
        store.put(key, lockOwner);
        scheduleEviction(key, 10 * 60 * 1000L); // Lock for 10 minutes
        return true;
    }

    @Override
    public synchronized void unlockSeat(Long showId, Long seatId, String lockOwner) {
        String key = "seatlock-" + showId + "-" + seatId;
        Object existingOwner = store.get(key);
        if (existingOwner != null && existingOwner.equals(lockOwner)) {
            store.remove(key);
        }
    }

    @Override
    public java.util.Set<Long> getLockedSeatsForShow(Long showId) {
        String prefix = "seatlock-" + showId + "-";
        return store.keySet().stream()
                .filter(k -> k.startsWith(prefix))
                .map(k -> Long.parseLong(k.substring(prefix.length())))
                .collect(java.util.stream.Collectors.toSet());
    }

    /* ---------- TTL ---------- */

    private void scheduleEviction(String key, long delayMs) {
        scheduler.schedule(() -> store.remove(key), delayMs, TimeUnit.MILLISECONDS);
    }
}
