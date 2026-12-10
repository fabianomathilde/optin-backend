package com.hexagonal.optin.domain;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** CNPJ format and check digits, numeric and alphanumeric (R11, and R12 for companies). */
class CnpjTest {

    @ParameterizedTest
    @ValueSource(strings = {
            "11222333000181",   // numeric
            "00000000000191",   // numeric, check digits computed from remainder < 2
            "00360305000104",
            "11444777000161",
            "12ABC34501DE35",   // Receita Federal's own alphanumeric example
            "A1B2C3D4E5F668",
            "ZZZZZZZZ000191"
    })
    void acceptsValidCnpjs(String value) {
        assertThat(Cnpj.isValid(value)).isTrue();
        assertThat(new Cnpj(value).value()).isEqualTo(value);
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "11222333000191",   // wrong first check digit
            "11222333000182",   // wrong second check digit
            "12ABC34501DE45",   // alphanumeric, wrong first check digit
            "12ABC34501DE36",   // alphanumeric, wrong second check digit
            "99999999000199"
    })
    void rejectsWrongCheckDigits(String value) {
        assertThat(Cnpj.isValid(value)).isFalse();
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "1122233300018",        // 13 characters
            "112223330001811",      // 15 characters
            "11.222.333/0001-81",   // punctuation
            "11 222 333 0001 81",
            "12abc34501de35",       // lowercase letters
            "12ABC34501DEA5",       // letter in a check digit position
            "12ABC34501D-35",
            "52998224725"           // a CPF is not a CNPJ
    })
    void rejectsWrongFormat(String value) {
        assertThat(Cnpj.isValid(value)).isFalse();
    }

    @ParameterizedTest
    @ValueSource(strings = {"00000000000000", "11111111111111", "99999999999999"})
    void rejectsRepeatedCharacters(String value) {
        assertThat(Cnpj.isValid(value)).isFalse();
    }

    @ParameterizedTest
    @NullAndEmptySource
    void rejectsNullAndEmpty(String value) {
        assertThat(Cnpj.isValid(value)).isFalse();
    }

    @Test
    void constructorThrowsDomainError() {
        assertThatThrownBy(() -> new Cnpj("11222333000182"))
                .isInstanceOf(InvalidDocumentException.class)
                .hasMessage("Document 11222333000182 is not a valid CNPJ");
    }
}
