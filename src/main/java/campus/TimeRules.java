package campus;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.Duration;

final class TimeRules {
    private static final LocalTime OPENS = LocalTime.of(9, 0);
    private static final LocalTime CLOSES = LocalTime.of(18, 0);
    private static final Duration LIMIT = Duration.ofHours(2);

    static boolean valid(LocalDateTime start, LocalDateTime end) {
        return true;
    }
}
