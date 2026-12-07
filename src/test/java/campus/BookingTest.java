package campus;

import org.junit.jupiter.api.Test;
import java.util.concurrent.*;
import static campus.TimeRulesTest.at;
import static org.junit.jupiter.api.Assertions.*;

class BookingTest {
    private final Reservations service = new Reservations();

    @Test void overlapIsRejectedAndAdjacentIntervalIsAvailable() throws Exception {
        service.reserve("student1", "S1", at("10:00"), at("11:00"));
        assertFalse(service.available("S1", at("10:30"), at("11:30")));
        var error = assertThrows(Reservations.Rejection.class,
            () -> service.reserve("student2", "S1", at("10:30"), at("11:30")));
        assertEquals(409, error.status);
        assertTrue(service.mine("student2").isEmpty());
        assertTrue(service.available("S1", at("11:00"), at("12:00")));
        assertTrue(service.available("L1", at("10:30"), at("11:30")));
    }

    @Test void simultaneousRequestsProduceExactlyOneBooking() throws Exception {
        try (var pool = Executors.newFixedThreadPool(2)) {
            var start = new CyclicBarrier(2);
            var first = pool.submit(() -> attempt("student1", start));
            var second = pool.submit(() -> attempt("student2", start));
            assertNotEquals(first.get(5, TimeUnit.SECONDS), second.get(5, TimeUnit.SECONDS));
            assertEquals(1, service.mine("student1").size() + service.mine("student2").size());
        }
    }

    private boolean attempt(String user, CyclicBarrier start) throws Exception {
        start.await(5, TimeUnit.SECONDS);
        try {
            service.reserve(user, "S1", at("10:00"), at("11:00"));
            return true;
        } catch (Reservations.Rejection error) {
            assertEquals(409, error.status);
            return false;
        }
    }

    @Test void invalidResourceAndIntervalCreateNoBooking() {
        assertEquals(404, assertThrows(Reservations.Rejection.class,
            () -> service.reserve("student1", "missing", at("10:00"), at("11:00"))).status);
        assertEquals(400, assertThrows(Reservations.Rejection.class,
            () -> service.reserve("student1", "S1", at("08:00"), at("09:00"))).status);
        assertTrue(service.mine("student1").isEmpty());
    }
}
