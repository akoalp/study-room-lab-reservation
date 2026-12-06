package campus;

import org.junit.jupiter.api.Test;
import java.net.URI;
import java.net.http.*;
import static org.junit.jupiter.api.Assertions.*;

class SmokeTest {
    @Test void healthEndpointResponds() throws Exception {
        var server = Server.start(0);
        try {
            var request = HttpRequest.newBuilder(URI.create(
                "http://localhost:" + server.getAddress().getPort() + "/health")).build();
            var response = HttpClient.newHttpClient().send(request, HttpResponse.BodyHandlers.ofString());
            assertEquals(200, response.statusCode());
            assertEquals("ok\n", response.body());
        } finally {
            server.stop(0);
        }
    }
}
