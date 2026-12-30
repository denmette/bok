package dev.casteels.baropkamp.account;

import java.net.http.HttpClient;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Duration;
import java.util.HexFormat;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

/**
 * The Leaked Password Service through the Have I Been Pwned Pwned Passwords range API: only the first 5
 * characters of the SHA-1 hash are sent, and the suffixes it answers are compared here (NFR-026).
 */
@Component
class LeakedPasswordServiceRestClient implements LeakedPasswordServiceClient {

    // NFR-026: no answer within 2 seconds skips the check
    private static final Duration TIMEOUT = Duration.ofSeconds(2);

    private final RestClient restClient;

    @Autowired
    LeakedPasswordServiceRestClient(@Value("${baropkamp.leaked-password-service.base-url}") String baseUrl) {
        this(RestClient.builder().requestFactory(requestFactory()), baseUrl);
    }

    LeakedPasswordServiceRestClient(RestClient.Builder builder, String baseUrl) {
        this.restClient = builder.baseUrl(baseUrl).build();
    }

    private static JdkClientHttpRequestFactory requestFactory() {
        JdkClientHttpRequestFactory factory = new JdkClientHttpRequestFactory(
                HttpClient.newBuilder().connectTimeout(TIMEOUT).build());
        factory.setReadTimeout(TIMEOUT);
        return factory;
    }

    /** UC-048 BR-004 — GET /range/{first 5 hash characters}, with Add-Padding. */
    @Override
    public boolean knownFromDataLeak(String password) {
        String hash = sha1(password);
        String body;
        try {
            body = restClient.get()
                    .uri("/range/{prefix}", hash.substring(0, 5))
                    // NFR-026: padding hides from the network how many suffixes the prefix has
                    .header("Add-Padding", "true")
                    .retrieve()
                    .body(String.class);
        }
        catch (RestClientException ex) {
            // NFR-026: no connection, no answer in time, or no usable answer
            throw new LeakedPasswordServiceUnavailableException(ex);
        }
        String suffix = hash.substring(5);
        // each line is SUFFIX:COUNT; the padding lines have the count 0 and are no leak
        return body != null && body.lines()
                .map(line -> line.strip().split(":"))
                .anyMatch(parts -> parts.length == 2 && parts[0].equalsIgnoreCase(suffix)
                        && !parts[1].strip().equals("0"));
    }

    private static String sha1(String password) {
        try {
            return HexFormat.of().withUpperCase().formatHex(
                    MessageDigest.getInstance("SHA-1").digest(password.getBytes(StandardCharsets.UTF_8)));
        }
        catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException(ex);
        }
    }
}
