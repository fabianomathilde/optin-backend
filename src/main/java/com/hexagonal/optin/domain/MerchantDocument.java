package com.hexagonal.optin.domain;

/** The document of a merchant (R12): a CPF (individual) or a CNPJ (company). */
public sealed interface MerchantDocument permits Cpf, Cnpj {

    String value();

    /** Parses a merchant document: 11 characters is a CPF, anything else must be a CNPJ. */
    static MerchantDocument of(String value) {
        if (value != null && value.length() == 11) {
            return new Cpf(value);
        }
        if (Cnpj.isValid(value)) {
            return new Cnpj(value);
        }
        throw new InvalidDocumentException(value, "CPF or CNPJ");
    }

    /** True when {@code value} is a valid CPF or a valid CNPJ (R12). */
    static boolean isValid(String value) {
        return Cpf.isValid(value) || Cnpj.isValid(value);
    }
}
