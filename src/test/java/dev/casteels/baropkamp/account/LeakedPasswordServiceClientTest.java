package dev.casteels.baropkamp.account;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServiceUnavailable;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import dev.casteels.baropkamp.usecase.UseCase;
import com.sun.net.httpserver.HttpServer;
import java.net.InetSocketAddress;
import java.net.SocketTimeoutException;
import java.time.Duration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

/**
 * The adapter of the Leaked Password Service against a stub of the Pwned Passwords range API: GET /range/{the
 * first 5 characters of the uppercase SHA-1 hash} with Add-Padding, answered with SUFFIX:COUNT lines (NFR-026).
 */
class LeakedPasswordServiceClientTest {

    private static final String BASE_URL = "https://pwned.example.test";
    // the SHA-1 of "password" is 5BAA61E4C9B93F3F0682250B6CF8331B7EE68FD8
    private static final String RANGE = BASE_URL + "/range/5BAA6";
    private static final String SUFFIX = "1E4C9B93F3F0682250B6CF8331B7EE68FD8";

    private MockRestServiceServer server;
    private LeakedPasswordServiceClient client;

    @BeforeEach
    void setUp() {
        RestClient.Builder builder = RestClient.builder();
        server = MockRestServiceServer.bindTo(builder).build();
        client = new LeakedPasswordServiceRestClient(builder, BASE_URL);
    }

    @Test
    @UseCase(id = "UC-048", scenario = "A2: New Password Refused", businessRules = "BR-004",
            requirements = "NFR-026")
    void sendsOnlyTheFirstFiveHashCharactersWithPaddingAndFindsTheLeak() {
        server.expect(requestTo(RANGE)).andExpect(method(HttpMethod.GET))
                .andExpect(header("Add-Padding", "true"))
                .andRespond(withSuccess("0018A45C4D1DEF81644B54AB7F969B88D65:1\r\n" + SUFFIX + ":10434004\r\n",
                        MediaType.TEXT_PLAIN));

        assertThat(client.knownFromDataLeak("password")).isTrue();
        server.verify();
    }

    @Test
    @UseCase(id = "UC-048", scenario = "A2: New Password Refused", businessRules = "BR-004",
            requirements = "NFR-026")
    void aSuffixThatIsNotListedIsNoLeak() {
        server.expect(requestTo(RANGE)).andRespond(withSuccess(
                "0018A45C4D1DEF81644B54AB7F969B88D65:1\r\n00D4F6E8FA6EECAD2A3AA415EEC418D38EC:2\r\n",
                MediaType.TEXT_PLAIN));

        assertThat(client.knownFromDataLeak("password")).isFalse();
    }

    @Test
    @UseCase(id = "UC-048", scenario = "A2: New Password Refused", businessRules = "BR-004",
            requirements = "NFR-026")
    void aPaddingLineWithTheCountZeroIsNoLeak() {
        server.expect(requestTo(RANGE)).andRespond(withSuccess(SUFFIX + ":0\r\n", MediaType.TEXT_PLAIN));

        assertThat(client.knownFromDataLeak("password")).isFalse();
    }

    @Test
    @UseCase(id = "UC-048", scenario = "A2: New Password Refused", businessRules = "BR-004",
            requirements = "NFR-026")
    void noAnswerInTimeIsTheServiceUnavailable() {
        server.expect(requestTo(RANGE)).andRespond(request -> {
            throw new SocketTimeoutException("stubbed: no answer");
        });

        assertThatThrownBy(() -> client.knownFromDataLeak("password"))
                .isInstanceOf(LeakedPasswordServiceUnavailableException.class)
                .hasMessage("The Leaked Password Service gave no answer");
    }

    @Test
    @UseCase(id = "UC-048", scenario = "A2: New Password Refused", businessRules = "BR-004",
            requirements = "NFR-026")
    void anErrorStatusIsNoAnswer() {
        server.expect(requestTo(RANGE)).andRespond(withServiceUnavailable());

        assertThatThrownBy(() -> client.knownFromDataLeak("password"))
                .isInstanceOf(LeakedPasswordServiceUnavailableException.class);
    }

    @Test
    @UseCase(id = "UC-048", scenario = "A2: New Password Refused", businessRules = "BR-004",
            requirements = "NFR-026")
    void anAnswerAfterTwoSecondsIsNoAnswer() throws Exception {
        HttpServer slow = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        slow.createContext("/range/", exchange -> {
            try {
                Thread.sleep(3000);
                exchange.sendResponseHeaders(200, 0);
            }
            catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
            }
            finally {
                exchange.close();
            }
        });
        slow.start();
        try {
            // the production constructor, with its request factory and timeouts
            var production = new LeakedPasswordServiceRestClient("http://127.0.0.1:" + slow.getAddress().getPort());
            long start = System.nanoTime();
            assertThatThrownBy(() -> production.knownFromDataLeak("password"))
                    .isInstanceOf(LeakedPasswordServiceUnavailableException.class);
            assertThat(Duration.ofNanos(System.nanoTime() - start)).isBetween(Duration.ofMillis(1900),
                    Duration.ofMillis(2500));
        }
        finally {
            slow.stop(0);
        }
    }
}
