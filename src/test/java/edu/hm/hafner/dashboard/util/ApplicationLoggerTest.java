package edu.hm.hafner.dashboard.util;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;

import edu.hm.hafner.util.SerializableTest;
import java.util.concurrent.locks.ReentrantLock;
import nl.jqno.equalsverifier.EqualsVerifier;
import nl.jqno.equalsverifier.Warning;
import org.assertj.core.api.recursive.comparison.RecursiveComparisonConfiguration;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InOrder;

/**
 * Tests the class {@link ApplicationLogger}.
 *
 * @author Ullrich Hafner
 */
class ApplicationLoggerTest extends SerializableTest<ApplicationLogger> {
    private static final int SKIPPED_SIZE = 1;

    @ParameterizedTest(name = "Should initialize an empty instance with maxErrors = {0}")
    @ValueSource(ints = {-1, 0, -10})
    @DisplayName("Should throw exception when maxErrors is not positive")
    void shouldThrowExceptionWhenMaxErrorsIsNotPositive(final int maxErrors) {
        assertThatIllegalArgumentException()
                .isThrownBy(() -> new ApplicationLogger(maxErrors))
                .withMessageContaining("'%s'".formatted(maxErrors));
    }

    @ParameterizedTest(name = "Should initialize an empty instance with maxErrors = {0}")
    @ValueSource(ints = {1, 5, 10})
    @DisplayName("Should initialize an empty instance with maxErrors")
    void shouldLogNothing(final int maxErrors) {
        var empty = new ApplicationLogger(maxErrors);

        assertThat(empty.getInfoMessages()).isEmpty();
        assertThat(empty.infoSize()).isZero();

        assertThat(empty.getErrorMessages()).isEmpty();
        assertThat(empty.errorsSize()).isZero();
        assertThat(empty.hasErrors()).isFalse();

        assertThat(empty.isEmpty()).isTrue();
        assertThat(empty.isNotEmpty()).isFalse();
    }

    @Test
    void shouldLogAllErrors() {
        var logger = new ApplicationLogger(5);

        assertThat(logger.getErrorMessages()).isEmpty();

        logger.logError("1");
        assertThat(logger.getErrorMessages()).hasSize(1).containsExactly("1");

        assertThat(logger.errorsSize()).isEqualTo(1);
        assertThat(logger.hasErrors()).isTrue();

        assertThat(logger.getInfoMessages()).isEmpty();
        assertThat(logger.infoSize()).isZero();
        assertThat(logger.isEmpty()).isFalse();
        assertThat(logger.isNotEmpty()).isTrue();

        logger.logError("2");
        assertThat(logger.getErrorMessages()).hasSize(2).containsExactly("1", "2");

        assertThat(logger.errorsSize()).isEqualTo(2);
        assertThat(logger.hasErrors()).isTrue();

        assertThat(logger.getInfoMessages()).isEmpty();
        assertThat(logger.infoSize()).isZero();
        assertThat(logger.isEmpty()).isFalse();
        assertThat(logger.isNotEmpty()).isTrue();

        logger.logError("3");
        assertThat(logger.getErrorMessages()).hasSize(3).containsExactly("1", "2", "3");

        logger.logError("4");
        assertThat(logger.getErrorMessages()).hasSize(4).containsExactly("1", "2", "3", "4");

        logger.logError("5");
        assertThat(logger.getErrorMessages()).hasSize(5).containsExactly("1", "2", "3", "4", "5");

        assertThat(logger.errorsSize()).isEqualTo(5);
    }

    @Test
    void shouldSkipAdditionalErrors() {
        var logger = new ApplicationLogger(5);

        for (int i = 1; i < 8; i++) {
            logger.logException(new IllegalStateException(String.valueOf(i)), "%d", i);
        }

        assertThat(logger.errorsSize()).isEqualTo(7);

        assertThat(logger.getErrorMessages())
                .contains(
                        "1",
                        "2",
                        "3",
                        "4",
                        "5",
                        "java.lang.IllegalStateException: 1",
                        "java.lang.IllegalStateException: 2",
                        "java.lang.IllegalStateException: 3",
                        "java.lang.IllegalStateException: 4",
                        "java.lang.IllegalStateException: 5",
                        "  ... skipped logging of 2 additional errors ...");

        assertThat(logger.getErrorMessages())
                .doesNotContain("6", "java.lang.IllegalStateException: 6", "7", "java.lang.IllegalStateException: 7");
    }

    @Test
    void shouldMergeLogger() {
        var parent = new ApplicationLogger();

        parent.logInfo("parent Info 1");

        assertThat(parent.infoSize()).isEqualTo(1);

        assertThat(parent.getErrorMessages()).isEmpty();
        assertThat(parent.errorsSize()).isZero();
        assertThat(parent.hasErrors()).isFalse();

        assertThat(parent.isEmpty()).isFalse();
        assertThat(parent.isNotEmpty()).isTrue();

        parent.logError("parent Error 1");

        var child = new ApplicationLogger();
        child.logInfo("child Info 1");
        child.logError("child Error 1");

        parent.merge(child);

        assertThat(parent.getInfoMessages()).containsExactly("parent Info 1", "child Info 1");
        assertThat(parent.getErrorMessages()).containsExactly("parent Error 1", "child Error 1");
        assertThat(parent.errorsSize()).isEqualTo(1);
    }

    @Test
    void shouldSkipEmptyErrorLogWhenMerging() {
        var parent = new ApplicationLogger();

        parent.logInfo("parent Info 1");

        var child = new ApplicationLogger();
        child.logInfo("child Info 1");
        child.logError("child Error 1");

        parent.merge(child);

        assertThat(parent.getInfoMessages()).containsExactly("parent Info 1", "child Info 1");
        assertThat(parent.getErrorMessages()).containsExactly("child Error 1");
        assertThat(parent.errorsSize()).isZero();
    }

    @Test
    void shouldLogOnlyOneException() {
        var logger = new ApplicationLogger(1);

        logger.logException(new IllegalArgumentException("Cause"), "Logged Message");
        logger.logException(new IllegalArgumentException("Skipped"), "Skipped Message");

        assertThat(logger.getErrorMessages()).contains("Logged Message", "java.lang.IllegalArgumentException: Cause");
        assertThat(logger.getErrorMessages())
                .doesNotContain("Skipped Message", "java.lang.IllegalArgumentException: Skipped");
    }

    @Test
    void shouldLogAllExceptions() {
        var logger = new ApplicationLogger();

        logger.logException(new IllegalArgumentException("Cause"), "Logged Message");
        logger.logException(new IllegalArgumentException("Skipped"), "Skipped Message");

        assertThat(logger.getErrorMessages())
                .contains(
                        "Logged Message", "java.lang.IllegalArgumentException: Cause",
                        "Skipped Message", "java.lang.IllegalArgumentException: Skipped");
    }

    @Test
    void shouldLog20ErrorsByDefault() {
        var logger = createLogWith25Elements();

        assertThat(logger.getErrorMessages())
                .hasSize(10 + SKIPPED_SIZE)
                .contains("error9")
                .doesNotContain("error10")
                .contains("  ... skipped logging of 15 additional errors ...");
        assertThat(logger.getInfoMessages()).hasSize(25).contains("info0").contains("info24");
    }

    @Test
    void shouldAdhereToEquals() {
        EqualsVerifier.forClass(ApplicationLogger.class)
                .withIgnoredFields("lock")
                .withPrefabValues(ReentrantLock.class, new ReentrantLock(), new ReentrantLock())
                .suppress(Warning.NONFINAL_FIELDS)
                .verify();
    }

    @Override
    protected void assertThatRestoredInstanceEqualsOriginalInstance(
            final ApplicationLogger original, final ApplicationLogger restored) {
        assertThat(original)
                .usingRecursiveComparison(RecursiveComparisonConfiguration.builder()
                        .withIgnoredFields("lock")
                        .build())
                .isEqualTo(restored);
    }

    private ApplicationLogger createLogWith25Elements() {
        var logger = new ApplicationLogger(10);

        for (int i = 0; i < 25; i++) {
            logger.logError("error%d", i);
            logger.logInfo("info%d", i);
        }
        return logger;
    }

    @Override
    protected ApplicationLogger createSerializable() {
        return createLogWith25Elements();
    }

    /** Actually tests {@link SerializableTest}. */
    @Test
    void shouldManuallyUseSerializationHelpers() {
        var serializable = createSerializable();

        var bytes = toByteArray(serializable);
        var restored = restore(bytes);

        assertThatRestoredInstanceEqualsOriginalInstance(serializable, restored);
    }

    @Test
    void shouldCountMessages() {
        var logger = createLogWith25Elements();

        assertThat(logger.countInfoMessages("error")).isEqualTo(0);
        assertThat(logger.countInfoMessages("info")).isEqualTo(25);
        assertThat(logger.countErrorMessages("error")).isEqualTo(10);
        assertThat(logger.countErrorMessages("info")).isEqualTo(0);
    }

    @Test
    void shouldThrowExceptionWithMessage() {
        var logger = createLogWith25Elements();

        assertThatIllegalArgumentException().isThrownBy(() -> logger.countErrorMessages("[broken-regexp"));
    }

    @Test
    @SuppressWarnings("LockNotBeforeTry")
    void shouldLockAndUnlock() {
        ReentrantLock lock = mock(ReentrantLock.class);
        var logger = new ApplicationLogger(0, lock, true);

        InOrder inOrder = inOrder(lock);

        assertThat(logger.isEmpty()).isTrue();

        inOrder.verify(lock).lock();
        inOrder.verify(lock).unlock();

        logger.logInfo("test");

        inOrder.verify(lock).lock();
        inOrder.verify(lock).unlock();

        assertThat(logger.infoSize()).isEqualTo(1);

        inOrder.verify(lock).lock();
        inOrder.verify(lock).unlock();

        assertThat(logger.getInfoMessages()).containsExactly("test");

        inOrder.verify(lock).lock();
        inOrder.verify(lock).unlock();

        logger.logError("test");

        inOrder.verify(lock).lock();
        inOrder.verify(lock).unlock();

        assertThat(logger.errorsSize()).isEqualTo(1);

        inOrder.verify(lock).lock();
        inOrder.verify(lock).unlock();

        assertThat(logger.hasErrors()).isTrue();

        inOrder.verify(lock).lock();
        inOrder.verify(lock).unlock();

        assertThat(logger.getErrorMessages()).containsExactly("test");

        inOrder.verify(lock).lock();
        inOrder.verify(lock).unlock();

        logger.logException(new IllegalArgumentException("test"), "test");

        inOrder.verify(lock).lock();
        inOrder.verify(lock).unlock();

        logger.merge(new ApplicationLogger());

        inOrder.verify(lock).lock();
        inOrder.verify(lock).unlock();

        assertThat(logger.countInfoMessages("test")).isEqualTo(1);

        inOrder.verify(lock).lock();
        inOrder.verify(lock).unlock();
    }
}
