package com.hexagonal.optin.domain;

/** A document is not a valid CPF or CNPJ: wrong format or wrong check digits (R11, R12). */
public class InvalidDocumentException extends DomainException {

    /** @param expected what the document should be, e.g. "CNPJ" or "CPF or CNPJ" */
    public InvalidDocumentException(String document, String expected) {
        super("Document " + document + " is not a valid " + expected);
    }

    /** R11: the grantee must be a valid CNPJ. */
    public static InvalidDocumentException grantee(String document) {
        return new InvalidDocumentException(document, "CNPJ for the grantee (R11)");
    }

    /** R12: the merchant must be a valid CPF or CNPJ. */
    public static InvalidDocumentException merchant(String document) {
        return new InvalidDocumentException(document, "CPF or CNPJ for the merchant (R12)");
    }
}
