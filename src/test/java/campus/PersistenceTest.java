package campus;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.*;
import static campus.TimeRulesTest.at;
import static org.junit.jupiter.api.Assertions.*;

class PersistenceTest {
    @TempDir Path directory;

    @Test void restartPreservesCancellationAndActiveBooking() throws Exception {
        Path file = directory.resolve("bookings.tsv");
        var service = new Reservations(file);
        var first = service.reserve("student1", "L1", at("10:00"), at("11:00"));
        service.cancel("student1", false, first.id());
        var second = service.reserve("student2", "L1", at("10:00"), at("11:00"));
        var reopened = new Reservations(file);
        assertEquals(first.id(), reopened.mine("student1").getFirst().id());
        assertTrue(reopened.mine("student1").getFirst().cancelled());
        assertEquals(second, reopened.mine("student2").getFirst());
        assertFalse(reopened.available("L1", at("10:00"), at("11:00")));
        assertTrue(reopened.available("L1", at("11:00"), at("12:00")));
    }

    @Test void failedWriteDoesNotPublishUncommittedBooking() throws Exception {
        Path parent = directory.resolve("data");
        var service = new Reservations(parent.resolve("bookings.tsv"));
        Files.writeString(parent, "a regular file blocks directory creation");
        assertThrows(java.io.IOException.class,
            () -> service.reserve("student1", "L1", at("10:00"), at("11:00")));
        assertTrue(service.mine("student1").isEmpty());
        assertTrue(service.available("L1", at("10:00"), at("11:00")));
    }
}
