package edu.hm.hafner.dashboard.usecase;

import com.google.errorprone.annotations.FormatMethod;
import java.util.List;

/**
 * Service to log messages and exceptions during the execution of a use case. The logged messages can be retrieved as
 * lists of strings. This allows showing the logged messages in the user interface, e.g., in a table.
 *
 * @author Ullrich Hafner
 */
public interface LoggingService {
    /**
     * Returns all error messages.
     *
     * @return the error messages
     */
    List<String> getErrorMessages();

    /**
     * Returns all info messages.
     *
     * @return the info messages
     */
    List<String> getInfoMessages();

    /**
     * Logs the specified exception. Use this method to log any exception when composing this log.
     *
     * @param exception
     *         the exception to log
     * @param format
     *         A <a href="../util/Formatter.html#syntax">format string</a>
     * @param args
     *         Arguments referenced by the format specifiers in the format string. If there are more arguments than format
     *         specifiers, the extra arguments are ignored. The number of arguments is variable and may be zero.
     */
    @FormatMethod
    void logException(Exception exception, String format, Object... args);

    /**
     * Logs the specified error message. Use this method to log any error when composing this log.
     *
     * @param format
     *         a <a href="../util/Formatter.html#syntax">format string</a>
     * @param args
     *         Arguments referenced by the format specifiers in the format string. If there are more arguments than format
     *         specifiers, the extra arguments are ignored. The number of arguments is variable and may be zero.
     */
    @FormatMethod
    void logError(String format, Object... args);

    /**
     * Logs the specified information message. Use this method to log any useful information when composing this log.
     *
     * @param format
     *         a <a href="../util/Formatter.html#syntax">format string</a>
     * @param args
     *         Arguments referenced by the format specifiers in the format string. If there are more arguments than format
     *         specifiers, the extra arguments are ignored. The number of arguments is variable and may be zero.
     */
    @FormatMethod
    void logInfo(String format, Object... args);
}
