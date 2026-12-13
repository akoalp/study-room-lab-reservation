package campus;

import java.io.IOException;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.util.*;

final class Reservations {
    record Resource(String id, String name, String category) {}
    record Booking(UUID id, String resource, String owner, LocalDateTime start,
                   LocalDateTime end, boolean cancelled) {}
    static final class Rejection extends RuntimeException {
        private static final long serialVersionUID = 1L;
        final int status;
        Rejection(int status, String message) {
            super(message);
            this.status = status;
        }
    }

    static final List<Resource> RESOURCES = List.of(
        new Resource("S1", "Study Room 1", "Study room"),
        new Resource("S2", "Study Room 2", "Study room"),
        new Resource("L1", "Computing Laboratory", "Laboratory")
    );
    private List<Booking> bookings = new ArrayList<>();
    private Path file;

    Reservations() {}

    Reservations(Path file) throws IOException {
        this.file = file.toAbsolutePath();
        if (Files.exists(this.file)) {
            try {
                for (String row : Files.readAllLines(this.file)) {
                    String[] fields = row.split("\t", -1);
                    if (fields.length != 6 || !Set.of("true", "false").contains(fields[5])) {
                        throw new IllegalArgumentException("Invalid booking row");
                    }
                    bookings.add(new Booking(UUID.fromString(fields[0]), fields[1], fields[2],
                        LocalDateTime.parse(fields[3]), LocalDateTime.parse(fields[4]),
                        Boolean.parseBoolean(fields[5])));
                }
            } catch (RuntimeException error) {
                throw new IOException("Invalid reservation snapshot", error);
            }
        }
    }

    private static void checkInterval(String resource, LocalDateTime start, LocalDateTime end) {
        if (RESOURCES.stream().noneMatch(item -> item.id().equals(resource))) {
            throw new Rejection(404, "Unknown resource.");
        }
        if (!TimeRules.valid(start, end)) {
            throw new Rejection(400, "Choose a positive interval of up to two hours within 09:00–18:00 on one day.");
        }
    }

    private boolean occupied(String resource, LocalDateTime start, LocalDateTime end) {
        return bookings.stream().anyMatch(item -> !item.cancelled()
            && item.resource().equals(resource) && start.isBefore(item.end())
            && item.start().isBefore(end));
    }

    synchronized boolean available(String resource, LocalDateTime start, LocalDateTime end) {
        checkInterval(resource, start, end);
        return !occupied(resource, start, end);
    }

    synchronized Booking reserve(String user, String resource, LocalDateTime start, LocalDateTime end)
            throws IOException {
        if (!available(resource, start, end)) {
            throw new Rejection(409, "The resource is already reserved for this interval.");
        }
        Booking booking = new Booking(UUID.randomUUID(), resource, user, start, end, false);
        var updated = new ArrayList<>(bookings);
        updated.add(booking);
        save(updated);
        return booking;
    }

    synchronized List<Booking> mine(String user) {
        return bookings.stream().filter(item -> item.owner().equals(user)).toList();
    }

    synchronized Booking cancel(String actor, boolean administrator, UUID id) throws IOException {
        for (int index = 0; index < bookings.size(); index++) {
            Booking item = bookings.get(index);
            if (!item.id().equals(id)) {
                continue;
            }
            if (!administrator && !item.owner().equals(actor)) {
                throw new Rejection(403, "Only the owner or an administrator may cancel.");
            }
            if (item.cancelled()) {
                throw new Rejection(409, "The reservation is already cancelled.");
            }
            Booking cancelled = new Booking(id, item.resource(), item.owner(), item.start(), item.end(), true);
            var updated = new ArrayList<>(bookings);
            updated.set(index, cancelled);
            save(updated);
            return cancelled;
        }
        throw new Rejection(404, "Reservation not found.");
    }

    synchronized List<Booking> all(boolean administrator) {
        if (!administrator) {
            throw new Rejection(403, "Administrator access required.");
        }
        return List.copyOf(bookings);
    }

    private void save(List<Booking> updated) throws IOException {
        if (file != null) {
            Files.createDirectories(file.getParent());
            Path tmp = Files.createTempFile(file.getParent(), "reservations-", ".tmp");
            try {
                var rows = updated.stream().map(item -> String.join("\t",
                    item.id().toString(), item.resource(), item.owner(), item.start().toString(),
                    item.end().toString(), String.valueOf(item.cancelled()))).toList();
                Files.write(tmp, rows);
                Files.move(tmp, file, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } finally {
                Files.deleteIfExists(tmp);
            }
        }
        bookings = updated;
    }
}
