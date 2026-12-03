# Verification Log

The following scenarios were tested using sample documents through the InvoiceGuard application. Extracted values and validation results were checked through the application, Swagger API responses, and PostgreSQL records.

| # | Test document | Expected result | Actual result | Verification |
|---|---|---|---|---|
| 1 | Valid supplier invoice (Invoice #2) | Extract invoice details and classify GREEN | Correctly extracted vendor, invoice number, date and total. Status GREEN; decision PENDING. | Checked invoice details through GET API and application review page. |
| 2 | Duplicate supplier invoice (Invoice #3) | Detect matching vendor and invoice number; classify RED | Duplicate detected and status RED. | Checked duplicate validation result and invoice records in the database. |
| 3 | Invoice with incorrect total (Invoice #5 – ErgoZone Furniture) | Detect mismatch between subtotal, tax and total; classify RED | Extracted subtotal ₹82,000, tax ₹14,760 and total ₹96,670. Expected total was ₹96,760. Status RED. | Checked extracted values, validation flags and persisted line items through Swagger and PostgreSQL. |
| 4 | Resume PDF (Invoice #7) | Identify as a non-invoice document and prevent approval | Gemini identified the document as RESUME. Validation returned RED with an invalid document type flag. | Checked extracted document type and validation result through the API. |
| 5 | Invoice with missing tax information (Invoice #8 – Sunrise Office Supplies) | Detect incomplete amount information and classify AMBER | Extracted vendor, invoice number, date, subtotal and total. Tax was unavailable. Validation returned AMBER with an incomplete amount information flag. Clerk decision: NEEDS_REVIEW. | Checked extracted fields, validation result and invoice history in the application. |
| 6 | Clerk rejection workflow (Invoice #5) | Save the clerk's decision and maintain an audit record | Decision changed to REJECTED with the clerk's note. Audit event was persisted successfully. | Checked the invoice review page and GET audit-history API response. |

## Issues Identified and Checks Performed

1. **Duplicate detection:** The initial duplicate lookup expected a single matching record. Multiple matching records caused an incorrect result-size exception. Updated the repository method to return a list and compare existing invoice IDs.
2. **Incorrect invoice total:** The ErgoZone sample had an arithmetic mismatch. The Java validation service correctly identified the mismatch and assigned RED status.
3. **Non-invoice document:** A resume was uploaded to verify document classification. The extraction service identified it as RESUME, and validation prevented it from being treated as a valid supplier invoice.
4. **Missing tax information:** The Sunrise invoice demonstrated that incomplete amount information is flagged for manual review instead of being automatically approved.
5. **Audit history:** Verified that clerk decisions, notes, timestamps, and old/new decision values were saved and retrievable.

## Testing Notes

- Invoice extraction was checked against the uploaded documents.
- Validation decisions are made using Java business rules, not AI-generated classifications alone.
- Line items were verified in the database and through the line-items API.
- Clerk approval is blocked for RED invoices.
- Test results are retained, including validation failures, rather than treating every upload as successful.