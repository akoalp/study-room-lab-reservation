package campus;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.concurrent.Executors;

public final class Server {
    // Public synthetic identities for the isolated classroom demonstration.
    private static final Set<String> DEMO_USERS = Set.of("student1", "student2", "admin");

    static HttpServer start(int port) throws IOException {
        return start(port, new Reservations());
    }

    static HttpServer start(int port, Reservations service) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
        server.setExecutor(Executors.newVirtualThreadPerTaskExecutor());
        server.createContext("/", exchange -> {
            try (exchange) {
                try {
                    route(exchange, service);
                } catch (Reservations.Rejection error) {
                    send(exchange, error.status, "text/plain", error.getMessage());
                } catch (DateTimeParseException | IllegalArgumentException error) {
                    send(exchange, 400, "text/plain", "Invalid request fields.");
                } catch (IOException error) {
                    System.err.println("Request I/O failure: " + error.getClass().getSimpleName());
                    send(exchange, 500, "text/plain", "The request could not be saved or served.");
                }
            }
        });
        server.start();
        return server;
    }

    private static void route(HttpExchange exchange, Reservations service) throws IOException {
        String path = exchange.getRequestURI().getPath();
        String method = exchange.getRequestMethod();
        if (path.equals("/health") && method.equals("GET")) {
            send(exchange, 200, "text/plain", "ok\n");
            return;
        }
        if (path.equals("/") && method.equals("GET")) {
            try (var input = Server.class.getResourceAsStream("/index.html")) {
                if (input == null) {
                    throw new IOException("Missing index.html");
                }
                send(exchange, 200, "text/html", new String(input.readAllBytes(), StandardCharsets.UTF_8));
            }
            return;
        }
        String user = identity(exchange);
        boolean admin = user.equals("admin");
        Map<String, String> query = decode(exchange.getRequestURI().getRawQuery());
        String result;
        int status = 200;
        switch (method + " " + path) {
            case "GET /api/resources" -> result = String.join("\n", Reservations.RESOURCES.stream()
                .map(item -> String.join("\t", item.id(), item.name(), item.category())).toList());
            case "GET /api/availability" -> {
                boolean available = service.available(required(query, "resource"), time(query, "start"), time(query, "end"));
                result = available ? "Available" : "Occupied";
            }
            case "POST /api/bookings" -> {
                requireDemoAction(exchange);
                var booking = service.reserve(user, required(query, "resource"), time(query, "start"), time(query, "end"));
                result = booking.id().toString();
                status = 201;
            }
            case "GET /api/bookings" -> result = rows(service.mine(user));
            case "GET /api/admin/bookings" -> result = rows(service.all(admin));
            case "POST /api/cancel" -> {
                requireDemoAction(exchange);
                service.cancel(user, admin, UUID.fromString(required(query, "id")));
                result = "Cancelled";
            }
            default -> throw new Reservations.Rejection(404, "Endpoint not found.");
        }
        send(exchange, status, "text/plain", result);
    }

    private static void requireDemoAction(HttpExchange exchange) {
        if (!"1".equals(exchange.getRequestHeaders().getFirst("X-Reservation-Action"))) {
            throw new Reservations.Rejection(403, "Missing action header.");
        }
    }

    private static String identity(HttpExchange exchange) {
        String authorization = exchange.getRequestHeaders().getFirst("Authorization");
        if (authorization != null && authorization.startsWith("Basic ")) {
            try {
                String decoded = new String(Base64.getDecoder().decode(authorization.substring(6)), StandardCharsets.UTF_8);
                int delimiter = decoded.indexOf(':');
                if (delimiter > 0 && decoded.substring(delimiter + 1).equals("demo")) {
                    String user = decoded.substring(0, delimiter);
                    if (DEMO_USERS.contains(user)) {
                        return user;
                    }
                }
            } catch (IllegalArgumentException ignored) {
                // Malformed credentials follow the same rejection as unknown users.
            }
        }
        throw new Reservations.Rejection(401, "Choose a demo identity.");
    }

    private static Map<String, String> decode(String raw) {
        Map<String, String> fields = new HashMap<>();
        if (raw != null) {
            for (String pair : raw.split("&")) {
                String[] parts = pair.split("=", 2);
                if (parts.length != 2) {
                    throw new IllegalArgumentException("Malformed parameter");
                }
                String key = URLDecoder.decode(parts[0], StandardCharsets.UTF_8);
                if (fields.putIfAbsent(key, URLDecoder.decode(parts[1], StandardCharsets.UTF_8)) != null) {
                    throw new IllegalArgumentException("Repeated parameter");
                }
            }
        }
        return fields;
    }

    private static String required(Map<String, String> fields, String name) {
        String value = fields.get(name);
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Missing parameter");
        }
        return value;
    }

    private static LocalDateTime time(Map<String, String> fields, String name) {
        return LocalDateTime.parse(required(fields, name));
    }

    private static String rows(List<Reservations.Booking> bookings) {
        return String.join("\n", bookings.stream().map(item -> String.join("\t",
            item.id().toString(), item.resource(), item.owner(), item.start().toString(),
            item.end().toString(), item.cancelled() ? "Cancelled" : "Active")).toList());
    }

    private static void send(HttpExchange exchange, int status, String contentType, String message) throws IOException {
        byte[] bytes = message.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", contentType + "; charset=utf-8");
        exchange.getResponseHeaders().set("Cache-Control", "no-store");
        exchange.getResponseHeaders().set("X-Content-Type-Options", "nosniff");
        exchange.sendResponseHeaders(status, bytes.length == 0 ? -1 : bytes.length);
        if (bytes.length > 0) {
            exchange.getResponseBody().write(bytes);
        }
    }

    public static void main(String[] args) throws IOException {
        int port = Integer.parseInt(System.getenv().getOrDefault("PORT", "8080"));
        Path data = Path.of(System.getenv().getOrDefault("RESERVATION_FILE", "data/reservations.tsv"));
        start(port, new Reservations(data));
        System.out.println("Reservation server listening on port " + port);
    }
}
