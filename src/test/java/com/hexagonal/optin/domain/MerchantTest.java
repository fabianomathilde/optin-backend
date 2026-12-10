package com.hexagonal.optin.domain;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MerchantTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 11, 20);

    @ParameterizedTest
    @ValueSource(strings = {"11222333000181", "12ABC34501DE35", "52998224725"})
    void acceptsValidCnpjOrCpf(String document) {                              // R12
        assertThat(new Merchant(document, TODAY).document()).isEqualTo(document);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"1122233300018", "112223330001811", "11.222.333/0001-81", "1122233300018a",
            "11222333000182", "52998224726", "00000000000000", "11111111111"})
    void rejectsAnythingElse(String document) {                                // R12
        assertThatThrownBy(() -> new Merchant(document, TODAY))
                .isInstanceOf(InvalidDocumentException.class)
                .hasMessageContaining("R12");
    }
}
