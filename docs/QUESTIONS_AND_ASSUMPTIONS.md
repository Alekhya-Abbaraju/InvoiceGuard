# Questions & Assumptions

## Questions I Would Ask the Council

1. How did last month's double payment happen: a resubmitted invoice, supplier reminder, or corrected version?
2. Which finance system receives invoice data, and what format does it require (CSV, API)?
3. What proportion of invoices are digital PDFs, scans, or photos? How poor are the worst-quality scans?
4. Are there approval thresholds or second-approver requirements?
5. Can invoices be matched against purchase orders or an approved supplier list?
6. Which currencies, tax rules, and date formats are used?
7. Is sending invoice data to a third-party AI API permitted? Are there data residency requirements?
8. How are supplier bank-detail changes handled today?
9. Is an incorrectly extracted field worse than a slower review queue? How cautious should the system be?
10. How long must invoice records and audit logs be retained?

## Assumptions for This Demonstration

1. **Human approval:** A clerk always makes the final decision. The system never automatically approves invoices or makes payments.
2. **Document extraction:** Gemini is used to extract structured information. Extracted values are treated as untrusted input and checked by deterministic Java validation rules.
3. **Document types:** The application accepts supplier invoices for processing and identifies other document types, such as receipts, credit notes, resumes, and contracts, for rejection or review.
4. **Currencies:** Currency is extracted from the document rather than assuming a fixed currency or tax rate.
5. **Duplicate history:** Duplicate detection uses uploaded file hashes and normalized vendor and invoice-number matching. It only checks records available in this application's database.
6. **Amount validation:** Subtotal plus tax is compared with the extracted total using decimal arithmetic (`BigDecimal`). The current implementation does not apply a configurable rounding tolerance.
7. **External systems:** Integration with the council's finance system, purchase-order database, and approved supplier list is outside this demonstration's scope.
8. **AI and privacy:** Gemini API usage is for demonstration purposes. Production use would require council approval, privacy assessment, and confirmation of data residency requirements.
9. **Access control:** Authentication and role-based access are not implemented in this demo. A production system would require secure authentication, authorization, and audit controls.
10. **Test data:** Demonstration testing uses sample documents rather than real council financial records.

## Design Decisions

- GREEN means no validation issues were detected; clerk approval is still required.
- AMBER indicates missing or uncertain information that requires manual review.
- RED indicates a critical validation issue and prevents approval.
- Validation and approval rules are implemented in Java rather than delegated to the AI model.
- Clerk decisions and their notes are recorded in an audit history.
