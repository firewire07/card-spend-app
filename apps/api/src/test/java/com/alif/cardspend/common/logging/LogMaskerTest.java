package com.alif.cardspend.common.logging;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class LogMaskerTest {

    @ParameterizedTest
    @CsvSource(delimiter = '|', textBlock = """
            4111111111111111    | ****1111
            4111 1111 1111 1111 | ****1111
            4111-1111-1111-1111 | ****1111
            378282246310005     | ****0005
            """)
    void masksCardNumbers(String input, String expected) {
        assertThat(LogMasker.mask(input)).isEqualTo(expected);
    }

    @Test
    void masksCardNumberInsideJson() {
        String json = "{\"cardLast4\":\"4111 1111 1111 1111\",\"amount\":12.50}";

        assertThat(LogMasker.mask(json)).isEqualTo("{\"cardLast4\":\"****1111\",\"amount\":12.50}");
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "00000000-0000-0000-0000-000000000000",
            "7e01ac05-b961-45f0-a9eb-bf19573104b3",
            "2026-11-03T04:00:00Z",
            "12.50",
            "4821",
            "123456789012"
    })
    void leavesOtherValuesAlone(String input) {
        assertThat(LogMasker.mask(input)).isEqualTo(input);
    }

    @Test
    void handlesNullAndEmpty() {
        assertThat(LogMasker.mask(null)).isNull();
        assertThat(LogMasker.mask("")).isEmpty();
    }
}
