package com.hexagonal.optin.domain;

import java.time.LocalDate;
import java.util.Objects;

/**
 * A merchant on the merchant list (R2). Being on the list is what makes a merchant active.
 * The document is a CPF or a CNPJ with valid check digits (R12).
 */
public record Merchant(String document, LocalDate registeredOn) {

    public Merchant {
        Objects.requireNonNull(registeredOn, "registeredOn");
        if (!MerchantDocument.isValid(document)) {
            throw InvalidDocumentException.merchant(document);                       // R12
        }
    }
}
