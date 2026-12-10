package com.hexagonal.optin.domain;

/**
 * Brazilian company registry number (CNPJ), 14 characters, no punctuation.
 * Accepts the alphanumeric format in force since July 2026: 12 uppercase letters or digits followed by
 * 2 numeric check digits. Numeric CNPJs are a subset. Only the format and check digits are checked,
 * not whether the company is active.
 */
public record Cnpj(String value) implements MerchantDocument {

    private static final String FORMAT = "[0-9A-Z]{12}[0-9]{2}";
    private static final int[] WEIGHTS_FIRST = {5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2};
    private static final int[] WEIGHTS_SECOND = {6, 5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2};

    public Cnpj {
        if (!isValid(value)) {
            throw new InvalidDocumentException(value, "CNPJ");
        }
    }

    /** True when {@code value} has the CNPJ format and both check digits are correct. */
    public static boolean isValid(String value) {
        if (value == null || !value.matches(FORMAT) || CheckDigits.allSame(value)) {
            return false;
        }
        int first = CheckDigits.mod11(value, WEIGHTS_FIRST);
        int second = CheckDigits.mod11(value, WEIGHTS_SECOND);
        return value.charAt(12) - '0' == first && value.charAt(13) - '0' == second;
    }
}
