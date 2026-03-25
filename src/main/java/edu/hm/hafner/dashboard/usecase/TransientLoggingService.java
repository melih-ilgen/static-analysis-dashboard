package edu.hm.hafner.dashboard.usecase;

import com.google.errorprone.annotations.FormatMethod;
import edu.hm.hafner.dashboard.util.ApplicationLogger;
import java.util.List;
import org.springframework.stereotype.Service;

/**
 * A logger service that stores all messages in memory. This is useful for testing and for the case that no
 * logger service is configured. The messages can be retrieved using the {@link #getInfoMessages()}
 * and {@link #getErrorMessages()} methods.
 *
 * @author Ullrich Hafner
 */
@Service
public class TransientLoggingService implements LoggingService {
    private final ApplicationLogger applicationLogger = new ApplicationLogger();

    @FormatMethod
    @Override
    public void logInfo(final String format, final Object... args) {
        applicationLogger.logInfo(format, args);
    }

    @FormatMethod
    @Override
    public void logError(final String format, final Object... args) {
        applicationLogger.logError(format, args);
    }

    @FormatMethod
    @Override
    public void logException(final Exception exception, final String format, final Object... args) {
        applicationLogger.logException(exception, format, args);
    }

    @Override
    public List<String> getInfoMessages() {
        return applicationLogger.getInfoMessages();
    }

    @Override
    public List<String> getErrorMessages() {
        return applicationLogger.getErrorMessages();
    }
}
