package edu.hm.hafner.dashboard.usecase;

import static org.assertj.core.api.Assertions.*;

import java.util.List;
import org.junit.jupiter.api.Test;

class MessagesTableTest {
    private static final String MESSAGE = "Info Message";

    @Test
    void shouldCreateMessageModel() {
        var table = new MessagesTable();

        assertThat(table.getData()).isEmpty();

        table.add(MESSAGE);

        assertThat(table.getData()).containsExactly(List.of(MESSAGE));
    }
}
