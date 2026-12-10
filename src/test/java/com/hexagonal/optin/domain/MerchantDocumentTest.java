package com.hexagonal.optin.domain;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** R12: a merchant document is a valid CPF or a valid CNPJ. */
class MerchantDocumentTest {

    @Test
    void elevenDigitsIsACpf() {
        assertThat(MerchantDocument.of("52998224725")).isEqualTo(new Cpf("52998224725"));
    }

    @Test
    void fourteenCharactersIsACnpj() {
        assertThat(MerchantDocument.of("11222333000181")).isEqualTo(new Cnpj("11222333000181"));
        assertThat(MerchantDocument.of("12ABC34501DE35")).isEqualTo(new Cnpj("12ABC34501DE35"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"52998224725", "11222333000181", "12ABC34501DE35"})
    void acceptsValidCpfOrCnpj(String value) {
        assertThat(MerchantDocument.isValid(value)).isTrue();
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"52998224726", "11222333000182", "123", "529982247250", "00000000000"})
    void rejectsEverythingElse(String value) {
        assertThat(MerchantDocument.isValid(value)).isFalse();
        assertThatThrownBy(() -> MerchantDocument.of(value)).isInstanceOf(InvalidDocumentException.class);
    }
}
