package edu.hm.hafner.dashboard.usecase;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.NoSuchElementException;
import org.junit.jupiter.api.Test;

class TransientLoggingServiceTest {
    @Test
    void shouldCreateEmptyLogger() {
        var service = new TransientLoggingService();

        assertThat(service.getInfoMessages()).isEmpty();
        assertThat(service.getErrorMessages()).isEmpty();
    }

    @Test
    void shouldLogInfoAndErrorMessages() {
        var service = new TransientLoggingService();

        service.logInfo("%s %s %s", "Hello", "Info", "Message");
        service.logError("%s: %s", "Hello", "Error");
        service.logException(new NoSuchElementException("Nothing to see here"), "Exception message");

        assertThat(service.getInfoMessages()).containsExactly("Hello Info Message");
        assertThat(service.getErrorMessages())
                .contains("Hello: Error", "Exception message", "java.util.NoSuchElementException: Nothing to see here");
    }
}
