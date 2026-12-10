package com.hexagonal.optin.domain;

/**
 * Modulo-11 check digit used by both CPF and CNPJ (Receita Federal).
 * Each character is worth its code minus 48, so '0'..'9' are 0..9 and 'A'..'Z' are 17..42
 * (rule of the alphanumeric CNPJ; for digits it is the classic algorithm).
 */
final class CheckDigits {

    private CheckDigits() {
    }

    /** Check digit for {@code body} with the given weights (same length as the body). */
    static int mod11(CharSequence body, int[] weights) {
        int sum = 0;
        for (int i = 0; i < weights.length; i++) {
            sum += (body.charAt(i) - '0') * weights[i];
        }
        int remainder = sum % 11;
        return remainder < 2 ? 0 : 11 - remainder;
    }

    /** True when every character is the same, e.g. "00000000000" (valid checksum, never issued). */
    static boolean allSame(String value) {
        return value.chars().allMatch(c -> c == value.charAt(0));
    }
}
