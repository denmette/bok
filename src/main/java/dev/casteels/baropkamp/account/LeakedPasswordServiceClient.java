package dev.casteels.baropkamp.account;

/**
 * The Leaked Password Service, as UC-048 BR-004 (and through it UC-010 A2) calls it (NFR-026).
 */
public interface LeakedPasswordServiceClient {

    /**
     * UC-048 BR-004: whether the password appears among the passwords known from data leaks; the service never
     * receives the password itself nor its full hash.
     * @throws LeakedPasswordServiceUnavailableException when the service gives no answer in time
     */
    boolean knownFromDataLeak(String password);
}
