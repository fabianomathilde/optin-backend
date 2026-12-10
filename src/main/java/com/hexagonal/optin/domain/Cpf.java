package com.hexagonal.optin.domain;

/**
 * Brazilian individual taxpayer number (CPF), 11 digits, no punctuation.
 * Only the format and check digits are checked, not whether the person's CPF is regular.
 */
public record Cpf(String value) implements MerchantDocument {

    private static final String FORMAT = "[0-9]{11}";
    private static final int[] WEIGHTS_FIRST = {10, 9, 8, 7, 6, 5, 4, 3, 2};
    private static final int[] WEIGHTS_SECOND = {11, 10, 9, 8, 7, 6, 5, 4, 3, 2};

    public Cpf {
        if (!isValid(value)) {
            throw new InvalidDocumentException(value, "CPF");
        }
    }

    /** True when {@code value} has the CPF format and both check digits are correct. */
    public static boolean isValid(String value) {
        if (value == null || !value.matches(FORMAT) || CheckDigits.allSame(value)) {
            return false;
        }
        int first = CheckDigits.mod11(value, WEIGHTS_FIRST);
        int second = CheckDigits.mod11(value, WEIGHTS_SECOND);
        return value.charAt(9) - '0' == first && value.charAt(10) - '0' == second;
    }
}
