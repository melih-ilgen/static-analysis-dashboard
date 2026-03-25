package edu.hm.hafner.dashboard.util;

import com.google.errorprone.annotations.FormatMethod;
import edu.hm.hafner.util.VisibleForTesting;
import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.concurrent.locks.ReentrantLock;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;
import org.apache.commons.lang3.exception.ExceptionUtils;

/**
 * Provides a logger storage for information messages and a limited number of error messages. If the number of errors
 * exceeds the pre-defined limit, then further error messages will be skipped. This class is serializable and
 * thread-safe and can be used in a distributed environment.
 *
 * @author Ullrich Hafner
 */
public final class ApplicationLogger implements Serializable {
    @Serial
    private static final long serialVersionUID = -8552323621953159904L;

    private final int maxErrors;
    private final boolean unlimited;
    private int errors;

    @SuppressWarnings("PMD.LooseCoupling")
    private final ArrayList<String> infoMessages = new ArrayList<>();

    @SuppressWarnings("PMD.LooseCoupling")
    private final ArrayList<String> errorMessages = new ArrayList<>();

    private transient ReentrantLock lock = new ReentrantLock();

    /**
     * Creates a new {@link ApplicationLogger}. There will be no limit to the number of printed errors.
     */
    public ApplicationLogger() {
        this(0, new ReentrantLock(), true);
    }

    /**
     * Creates a new {@link ApplicationLogger}.  The error messages will not have a pre-defined title, you need to make
     * sure that there is a meaningful title before each error message. The specified limit defines the maximum number
     * of printed errors.
     *
     * @param maxErrors
     *         the maximum number of errors to log
     */
    public ApplicationLogger(final int maxErrors) {
        this(maxErrors, new ReentrantLock(), false);

        if (maxErrors < 1) {
            throw new IllegalArgumentException(String.format(
                    Locale.ENGLISH, "The specified maximum number of errors '%d' must be at least 1", maxErrors));
        }
    }

    @VisibleForTesting
    ApplicationLogger(final int maxErrors, final ReentrantLock lock, final boolean unlimited) {
        this.lock = lock;
        this.maxErrors = maxErrors;
        this.unlimited = unlimited;
    }

    /**
     * Called after deserialization to restore the transient field.
     *
     * @return this
     */
    @Serial
    private Object readResolve() {
        lock = new ReentrantLock();

        return this;
    }

    /**
     * Logs the specified information message. Use this method to log any useful information when composing this log.
     *
     * @param message
     *         the message to log
     */
    public void logInfo(final String message) {
        lock.lock();
        try {
            infoMessages.add(message);
        } finally {
            lock.unlock();
        }
    }

    /**
     * Logs the specified information message. Use this method to log any useful information when composing this log.
     *
     * @param format
     *         a <a href="../util/Formatter.html#syntax">format string</a>
     * @param args
     *         Arguments referenced by the format specifiers in the format string. If there are more arguments than
     *         format specifiers, the extra arguments are ignored. The number of arguments is variable and may be zero.
     */
    @FormatMethod
    public void logInfo(final String format, final Object... args) {
        logInfo(format.formatted(args));
    }

    /**
     * Logs the specified error message. Use this method to log any error when composing this log.
     *
     * @param message
     *         the error message
     */
    public void logError(final String message) {
        lock.lock();
        try {
            logErrorMessages(message);
        } finally {
            lock.unlock();
        }
    }

    /**
     * Logs the specified error message. Use this method to log any error when composing this log.
     *
     * @param format
     *         a <a href="../util/Formatter.html#syntax">format string</a>
     * @param args
     *         Arguments referenced by the format specifiers in the format string. If there are more arguments than
     *         format specifiers, the extra arguments are ignored. The number of arguments is variable and may be zero.
     */
    @FormatMethod
    public void logError(final String format, final Object... args) {
        logError(format.formatted(args));
    }

    private void logErrorMessages(final String message) {
        if (unlimited || errors < maxErrors) {
            errorMessages.add(message);
        }
        errors++; // count all errors, event those that are not logged
    }

    /**
     * Logs the specified exception. Use this method to log any exception when composing this log.
     *
     * @param exception
     *         the exception to log
     * @param format
     *         A <a href="../util/Formatter.html#syntax">format string</a>
     * @param args
     *         Arguments referenced by the format specifiers in the format string. If there are more arguments than
     *         format specifiers, the extra arguments are ignored. The number of arguments is variable and may be zero.
     */
    @FormatMethod
    public void logException(final Exception exception, final String format, final Object... args) {
        lock.lock();
        try {
            logErrorMessages(format.formatted(args));
            if (unlimited || errors <= maxErrors) { // only log the stack trace if the error has been logged
                errorMessages.addAll(Arrays.asList(ExceptionUtils.getRootCauseStackTrace(exception)));
            }
        } finally {
            lock.unlock();
        }
    }

    /**
     * Returns the total number of info messages that have been logged.
     *
     * @return the total number of info messages
     */
    public int infoSize() {
        lock.lock();
        try {
            return infoMessages.size();
        } finally {
            lock.unlock();
        }
    }

    /**
     * Returns the total number of errors that have been logged. Note that this number may be higher than the number of
     * error messages that are actually stored.
     *
     * @return the total number of errors
     */
    public int errorsSize() {
        lock.lock();
        try {
            return errors;
        } finally {
            lock.unlock();
        }
    }

    /**
     * Returns all info messages.
     *
     * @return the info messages
     */
    public List<String> getInfoMessages() {
        lock.lock();
        try {
            return List.copyOf(infoMessages);
        } finally {
            lock.unlock();
        }
    }

    /**
     * Returns the number of info messages that match the specified regular expression.
     *
     * @param regexp
     *         the regular expression to match
     *
     * @return the number of info messages that match the regular expression
     * @throws PatternSyntaxException
     *         If the expression's syntax is invalid
     * @see Pattern
     */
    public int countInfoMessages(final String regexp) {
        return count(regexp, infoMessages);
    }

    /**
     * Returns the number of error messages that match the specified regular expression.
     *
     * @param regexp
     *         the regular expression to match
     *
     * @return the number of error messages that match the regular expression
     * @throws PatternSyntaxException
     *         If the expression's syntax is invalid
     * @see Pattern
     */
    public int countErrorMessages(final String regexp) {
        return count(regexp, errorMessages);
    }

    private int count(final String regexp, final List<String> messages) {
        lock.lock();
        try {
            var pattern = Pattern.compile(regexp);

            int count = 0;
            for (String message : messages) {
                if (pattern.matcher(message).find()) {
                    count++;
                }
            }
            return count;
        } finally {
            lock.unlock();
        }
    }

    /**
     * Returns all error messages up to the configured limit.
     *
     * @return the error messages
     */
    public List<String> getErrorMessages() {
        lock.lock();
        try {
            var messages = new ArrayList<>(errorMessages);
            if (!unlimited && errors > maxErrors) {
                messages.add(String.format(
                        Locale.ENGLISH, "  ... skipped logging of %d additional errors ...", errors - maxErrors));
            }
            return messages;
        } finally {
            lock.unlock();
        }
    }

    /**
     * Returns whether there are error or info messages logged or not.
     *
     * @return {@code false} if messages have been logged, {@code true} otherwise
     */
    public boolean isEmpty() {
        lock.lock();
        try {
            return errors == 0 && infoMessages.isEmpty();
        } finally {
            lock.unlock();
        }
    }

    /**
     * Returns whether there are error or info messages logged or not.
     *
     * @return {@code true} if messages have been logged, {@code false} otherwise
     */
    public boolean isNotEmpty() {
        return !isEmpty();
    }

    /**
     * Returns whether there are error messages logged or not.
     *
     * @return {@code true} if error messages have been recorded, {@code false} otherwise
     */
    public boolean hasErrors() {
        lock.lock();
        try {
            return errors > 0;
        } finally {
            lock.unlock();
        }
    }

    /**
     * Merges the info and error messages of the other log. Note that in this use case that total number of errors is
     * not considered, all messages are merged regardless of the limit.
     *
     * @param other
     *         the log to merge
     */
    public void merge(final ApplicationLogger other) {
        lock.lock();
        try {
            infoMessages.addAll(other.getInfoMessages());
            errorMessages.addAll(other.getErrorMessages());
        } finally {
            lock.unlock();
        }
    }

    @Override
    public boolean equals(final Object o) {
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        var that = (ApplicationLogger) o;
        return maxErrors == that.maxErrors
                && unlimited == that.unlimited
                && errors == that.errors
                && Objects.equals(infoMessages, that.infoMessages)
                && Objects.equals(errorMessages, that.errorMessages);
    }

    @Override
    public int hashCode() {
        return Objects.hash(maxErrors, unlimited, errors, infoMessages, errorMessages);
    }
}
