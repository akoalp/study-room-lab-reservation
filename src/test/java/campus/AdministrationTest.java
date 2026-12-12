package campus;

import org.junit.jupiter.api.Test;
import static campus.TimeRulesTest.at;
import static org.junit.jupiter.api.Assertions.*;

class AdministrationTest {
    @Test void onlyStaffCanReadAllStatesAndOwners() throws Exception {
        var service = new Reservations();
        var booking = service.reserve("student1", "S1", at("10:00"), at("11:00"));
        service.reserve("student2", "S1", at("11:00"), at("12:00"));
        service.cancel("student1", false, booking.id());
        assertEquals(403, assertThrows(Reservations.Rejection.class, () -> service.all(false)).status);
        assertEquals(2, service.all(true).size());
        assertTrue(service.all(true).getFirst().cancelled());
        assertEquals("student2", service.all(true).getLast().owner());
        assertEquals(1, service.mine("student1").size());
    }
}
