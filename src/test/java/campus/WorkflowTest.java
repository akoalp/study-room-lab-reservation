package campus;

import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;
import java.net.URI;
import java.net.http.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.Base64;
import static org.junit.jupiter.api.Assertions.*;

class WorkflowTest {
    private static final String SLOT = "resource=S1&start=2030-01-10T10:00&end=2030-01-10T11:00";
    private final HttpClient client = HttpClient.newHttpClient();
    @TempDir Path directory;
    private HttpServer server;

    @BeforeEach void start() throws Exception {
        server = Server.start(0, new Reservations(directory.resolve("test.tsv")));
    }

    @AfterEach void stop() {
        server.stop(0);
    }

    @Test void studentChecksBooksAndReadsOwnBooking() throws Exception {
        assertEquals("Available", call("GET", "availability?" + SLOT, "student1").body());
        var confirmation = call("POST", "bookings?" + SLOT, "student1");
        assertEquals(201, confirmation.statusCode());
        assertTrue(call("GET", "bookings", "student1").body().contains(confirmation.body()));
        assertEquals("", call("GET", "bookings", "student2").body());
    }

    @Test void overlappingRequestFailsAndExistingBookingRemains() throws Exception {
        assertEquals(201, call("POST", "bookings?" + SLOT, "student1").statusCode());
        assertEquals(409, call("POST", "bookings?" + SLOT, "student2").statusCode());
        assertEquals("Occupied", call("GET", "availability?" + SLOT, "student2").body());
        assertEquals("", call("GET", "bookings", "student2").body());
    }

    @Test void staffCanInspectAndCancelWhileOtherStudentsCannot() throws Exception {
        String id = call("POST", "bookings?" + SLOT, "student1").body();
        assertEquals(403, call("POST", "cancel?id=" + id, "student2").statusCode());
        assertEquals(403, call("GET", "admin/bookings", "student2").statusCode());
        assertEquals(401, call("GET", "admin/bookings", "unknown").statusCode());
        assertEquals(200, call("POST", "cancel?id=" + id, "admin").statusCode());
        assertTrue(call("GET", "admin/bookings", "admin").body().contains("Cancelled"));
        assertEquals("Available", call("GET", "availability?" + SLOT, "student2").body());
    }

    private HttpResponse<String> call(String method, String path, String actor) throws Exception {
        String token = Base64.getEncoder().encodeToString((actor + ":demo").getBytes(StandardCharsets.UTF_8));
        var request = HttpRequest.newBuilder(URI.create(
                "http://localhost:" + server.getAddress().getPort() + "/api/" + path))
            .method(method, HttpRequest.BodyPublishers.noBody())
            .header("Authorization", "Basic " + token)
            .header("X-Reservation-Action", "1").build();
        return client.send(request, HttpResponse.BodyHandlers.ofString());
    }
}
