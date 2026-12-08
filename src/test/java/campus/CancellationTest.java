package campus;

import org.junit.jupiter.api.Test;
import java.util.UUID;
import static campus.TimeRulesTest.at;
import static org.junit.jupiter.api.Assertions.*;

class CancellationTest {
    private final Reservations service = new Reservations();

    @Test void ownerCanCancelAndReuseSlot() throws Exception {
        var booking = service.reserve("student1", "L1", at("10:00"), at("11:00"));
        assertTrue(service.cancel("student1", false, booking.id()).cancelled());
        assertEquals(409, assertThrows(Reservations.Rejection.class,
            () -> service.cancel("student1", false, booking.id())).status);
        assertTrue(service.available("L1", at("10:00"), at("11:00")));
        assertFalse(service.reserve("student2", "L1", at("10:00"), at("11:00")).cancelled());
    }

    @Test void unrelatedStudentCannotCancelAndStaffCan() throws Exception {
        var booking = service.reserve("student1", "S1", at("10:00"), at("11:00"));
        assertEquals(403, assertThrows(Reservations.Rejection.class,
            () -> service.cancel("student2", false, booking.id())).status);
        assertFalse(service.mine("student1").getFirst().cancelled());
        assertTrue(service.cancel("admin", true, booking.id()).cancelled());
    }

    @Test void missingReservationIsRejected() {
        assertEquals(404, assertThrows(Reservations.Rejection.class,
            () -> service.cancel("admin", true, UUID.randomUUID())).status);
    }
}
