package edu.hm.hafner.dashboard.util;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.Objects;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.InputStreamResource;
import org.springframework.core.io.InputStreamSource;

class InputStreamSourceReaderFactoryTest {
    @Test
    void shouldReadFile() throws IOException {
        var factory = new InputStreamSourceReaderFactory(
                new InputStreamResource(Objects.requireNonNull(getClass().getResourceAsStream("/test/pmd.xml"))),
                "pmd.xml",
                StandardCharsets.UTF_8);

        assertThat(factory.getFileName()).isEqualTo("pmd.xml");

        try (var bufferedReader = new BufferedReader(factory.create())) {
            var lines = bufferedReader.lines().toList();
            assertThat(lines).hasSize(419).first().isEqualTo("<?xml version=\"1.0\" encoding=\"UTF-8\"?>");
        }
    }

    @Test
    void shouldThrowRuntimeException() throws IOException {
        var input = mock(InputStreamSource.class);
        var forcedException = new IOException("Forced IO exception");
        when(input.getInputStream()).thenThrow(forcedException);

        var factory = new InputStreamSourceReaderFactory(input, "pmd.xml", StandardCharsets.UTF_8);

        assertThatThrownBy(factory::create)
                .isInstanceOf(UncheckedIOException.class)
                .hasCause(forcedException);
    }
}
