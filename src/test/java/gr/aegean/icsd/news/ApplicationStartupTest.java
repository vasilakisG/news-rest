package gr.aegean.icsd.news;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "news.db.url=jdbc:h2:mem:startup-test;DB_CLOSE_DELAY=-1")
class ApplicationStartupTest {
    @LocalServerPort
    private int port;

    @Test
    void providedDraftEndpointWorksOverHttp() throws Exception {
        var request = HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + port + "/api/drafts/2")).GET().build();
        var result = HttpClient.newHttpClient().send(request, HttpResponse.BodyHandlers.ofString());
        assertEquals(200, result.statusCode());
        assertTrue(result.body().contains("DRAFT"));
        assertTrue(result.headers().firstValue("Content-Type").orElse("").contains("application/json"));
    }
}
