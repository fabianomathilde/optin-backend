package com.hexagonal.optin.domain;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** CPF format and check digits (R12 for individual merchants). */
class CpfTest {

    @ParameterizedTest
    @ValueSource(strings = {"52998224725", "11144477735", "12345678909", "00000000191"})
    void acceptsValidCpfs(String value) {
        assertThat(Cpf.isValid(value)).isTrue();
        assertThat(new Cpf(value).value()).isEqualTo(value);
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "52998224735",   // wrong first check digit
            "52998224726",   // wrong second check digit
            "11144477725",
            "11144477736"
    })
    void rejectsWrongCheckDigits(String value) {
        assertThat(Cpf.isValid(value)).isFalse();
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "5299822472",       // 10 digits
            "529982247250",     // 12 digits
            "529.982.247-25",   // punctuation
            "5299822472A",      // letter
            "11222333000181"    // a CNPJ is not a CPF
    })
    void rejectsWrongFormat(String value) {
        assertThat(Cpf.isValid(value)).isFalse();
    }

    @ParameterizedTest
    @ValueSource(strings = {"00000000000", "11111111111", "99999999999"})
    void rejectsRepeatedDigits(String value) {
        assertThat(Cpf.isValid(value)).isFalse();
    }

    @ParameterizedTest
    @NullAndEmptySource
    void rejectsNullAndEmpty(String value) {
        assertThat(Cpf.isValid(value)).isFalse();
    }

    @Test
    void constructorThrowsDomainError() {
        assertThatThrownBy(() -> new Cpf("52998224726"))
                .isInstanceOf(InvalidDocumentException.class)
                .hasMessage("Document 52998224726 is not a valid CPF");
    }
}
