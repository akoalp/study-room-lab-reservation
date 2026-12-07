package campus;

import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class TimeRulesTest {
    static LocalDateTime at(String time) {
        return LocalDateTime.parse("2030-01-10T" + time);
    }

    @Test void acceptsOpeningAndClosingBoundaries() {
        assertTrue(TimeRules.valid(at("09:00"), at("11:00")));
        assertTrue(TimeRules.valid(at("16:00"), at("18:00")));
    }

    @Test void rejectsOutsideHoursOrDuration() {
        assertAll(
            () -> assertFalse(TimeRules.valid(at("08:59"), at("10:00"))),
            () -> assertFalse(TimeRules.valid(at("17:30"), at("18:01"))),
            () -> assertFalse(TimeRules.valid(at("09:00"), at("11:01"))),
            () -> assertFalse(TimeRules.valid(at("10:00"), at("10:00"))),
            () -> assertFalse(TimeRules.valid(at("11:00"), at("10:00"))),
            () -> assertFalse(TimeRules.valid(at("17:00"), at("10:00").plusDays(1)))
        );
    }
}
