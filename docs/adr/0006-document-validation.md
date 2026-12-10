# 0006 — Document validation: R11 (grantee CNPJ) and R12 (merchant CPF or CNPJ)

- **Status:** Proposed (awaiting human review and acceptance)
- **Date:** 2026-12-10
- **Phase:** 1 (domain rules, follow-up to ADR 0003)

## Context

Until now a document was only checked for format (14 digits) in `Merchant`, and the grantee was not
checked at all. Two new rules are required:

| ID  | Rule | Enforced in | Error on violation |
|-----|------|-------------|--------------------|
| R11 | The grantee document must be a valid Brazilian CNPJ. | `OptIn.grant`. | `InvalidDocumentException` → 422 |
| R12 | The merchant document must be a valid Brazilian CPF or CNPJ. | `OptIn.grant` and the `Merchant` constructor (so `PUT /merchants/{document}` too). | `InvalidDocumentException` → 422 |

"Valid" means format and check digits only. Whether the document is active at the Receita Federal is
out of scope (that would be an external registry check, phase 5).

Since July 2026 the Receita Federal issues **alphanumeric CNPJs**: 12 characters `[0-9A-Z]` followed by
2 numeric check digits. The check digits use the same modulo-11 weights, with each character worth its
ASCII code minus 48. Numeric CNPJs are a subset of this format.

## Decision

- New value objects in `domain`, plain Java records with no framework imports:
  - `Cnpj`: pattern `[0-9A-Z]{12}[0-9]{2}`, check digits, alphanumeric accepted (decided by Fabiano).
  - `Cpf`: pattern `[0-9]{11}`, check digits.
  - `MerchantDocument`: sealed interface permitting only `Cpf` and `Cnpj`; `of(String)` picks by length.
  - `CheckDigits`: package-private modulo-11 helper shared by both.
  - Documents with all characters equal (`00000000000`, `11111111111111`...) are rejected even though
    their checksum passes, because they are never issued.
- Each value object exposes `isValid(String)` and validates in its compact constructor.
- Only canonical input is accepted: no punctuation, uppercase letters only. The service does not normalise
  input, so `12abc...` and `12ABC...` cannot become two different merchants.
- The aggregates (`OptIn`, `Merchant`) and the ports keep `String` fields for now. The rules call the
  value objects' `isValid`, so no adapter, mapper or migration changes.
- `InvalidDocumentException` messages name the rule (`... for the grantee (R11)`, `... for the merchant (R12)`).
- Contract first: `optin-api.yaml` (v0.3.0) replaces the single `Document` schema with `Cnpj`, `Cpf` and
  `MerchantDocument` (`oneOf` CPF or CNPJ). Grantee fields use `Cnpj`, merchant fields use `MerchantDocument`.
- Document checks run first in `OptIn.grant`, before the date rules, and before R1/R2 in the service.

## Alternatives considered

- **Numeric CNPJs only.** Rejected: valid companies registered since July 2026 would be refused.
- **Type the aggregate fields and ports as `Cnpj` / `MerchantDocument`.** Better long-term (the type
  system then guarantees the rule), but it touches both persistence adapters, the REST mappers, the port
  signatures and the contract test. Deferred to a separate step to keep this change small.
- **Validate in the REST adapter (Bean Validation or the OpenAPI pattern).** Rejected: business rules
  live in the domain (ADR 0002). The YAML pattern documents the format only.
- **Normalise input (strip punctuation, uppercase).** Rejected for now: the API declares the canonical
  form; normalising is an adapter concern if it is ever needed.

## Consequences

- Merchants can now be individuals (CPF): `PUT /merchants/{cpf}`, the `merchant` field of `POST /opt-ins`
  and `GET /merchants/{cpf}/opt-ins` accept 11 digits. Columns are `VARCHAR(14)`, so no migration.
- Existing rows are not re-validated: reading from the database uses the canonical record constructor of
  `OptIn` (no checks), and merchant rows are only written. An invalid document already stored stays readable.
- Grantees cannot be CPFs (R11): a CPF grantee is refused with 422.
- Unit tests: `CnpjTest`, `CpfTest`, `MerchantDocumentTest`, plus R11/R12 cases in `OptInTest`,
  `MerchantTest`, `OptInServiceTest`, `MerchantServiceTest` and the controller tests.
- Not yet checked by ArchUnit in this branch: the `ArchitectureTest` is on another branch. The new classes
  import only `java.*`, so they satisfy its rules.
