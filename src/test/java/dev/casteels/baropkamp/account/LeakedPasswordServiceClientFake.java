package dev.casteels.baropkamp.account;

import java.io.IOException;
import java.util.HashSet;
import java.util.Set;

/**
 * The Leaked Password Service in the tests: knows only the passwords a test marks as leaked, and gives no answer
 * after {@link #noAnswer()}. No test reaches the real service.
 */
public class LeakedPasswordServiceClientFake implements LeakedPasswordServiceClient {

    private final Set<String> leaked = new HashSet<>();
    private boolean answers = true;

    @Override
    public boolean knownFromDataLeak(String password) {
        if (!answers) {
            throw new LeakedPasswordServiceUnavailableException(new IOException("stubbed: no answer"));
        }
        return leaked.contains(password);
    }

    /** The password appears among the passwords known from data leaks. */
    public void leaked(String password) {
        leaked.add(password);
    }

    /** NFR-026: from now on the service gives no answer within 2 seconds. */
    public void noAnswer() {
        answers = false;
    }

    public void reset() {
        leaked.clear();
        answers = true;
    }
}
