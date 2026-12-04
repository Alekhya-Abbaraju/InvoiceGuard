# The Invoice That Almost Got Paid: Sai Sri Alekhya Abbaraju By Sai Sri Alekhya Abbaraju

## The Problem Overview

Supplier invoice processing is an important part of accounts-payable operations, but manually reviewing every invoice can be time-consuming and error-prone. Duplicate submissions, incorrect invoice totals, missing tax information, and invalid documents can go unnoticed, potentially resulting in duplicate or incorrect payments. Differences in invoice formats and document quality make verification even more challenging.

I built InvoiceGuard to address these challenges by combining AI-assisted document extraction with deterministic Java-based validation. It extracts important invoice details, checks for duplicates and inconsistencies, and highlights potential risks through clear validation statuses. This helps accounts-payable teams identify problematic invoices earlier, reduces repetitive manual checking, and allows clerks to make more informed approval decisions while keeping final control with a human reviewer.

## Questions, Answers & Open Questions

While designing InvoiceGuard, I considered how duplicate invoices occur, which document formats should be supported, how invoice totals should be validated, and who should have final approval authority.

**Questions considered and decisions for this prototype:**

- **Should invoices be automatically approved?** No. A human clerk makes the final decision.
- **How should duplicates be detected?** Using file hashes and normalized vendor names and invoice numbers.
- **How should incorrect totals be handled?** Java business rules check arithmetic consistency and flag mismatches.
- **What happens when information is missing?** The invoice is flagged for manual review.
- **Should the system initiate payments?** No. It only supports verification and review.

**Questions I'd still ask:**

- Which accounting system needs to be integrated?
- Are purchase orders and supplier master records available?
- What are the required data-retention and privacy policies?
- Are multiple approval levels or configurable approval limits needed?

See `docs/QUESTIONS_AND_ASSUMPTIONS.md` for the detailed questions and assumptions.
## Assumptions I Made

- A human clerk makes the final approval decision; the application does not initiate payments.
- AI extracts information, while Java business rules handle validation.
- GREEN means no validation issues found, AMBER requires manual review, and RED indicates critical issues that prevent approval.
- Duplicate detection uses file hashes and normalized vendor names and invoice numbers.
- No fixed currency, tax rate, or rounding tolerance is assumed.
- External accounting integrations and authentication are outside the prototype scope.

## What I Built and How to Run It

InvoiceGuard is an AI-assisted invoice verification application built using Java 21, Spring Boot, React, PostgreSQL, and Gemini AI.

Features include:
- PDF and image invoice uploads.
- AI-powered invoice data extraction and document classification.
- Duplicate invoice detection.
- Java-based validation of required fields and arithmetic consistency.
- GREEN, AMBER, and RED risk classification.
- Clerk review, rejection notes, and audit history.

### Prerequisites

- JDK 21
- IntelliJ IDEA or another Java IDE
- Node.js and npm
- PostgreSQL
- Gemini API key

### Local Setup

**1. Database**

Create a PostgreSQL database named `invoiceguard`.

Configure the invoice service:

DB_URL=jdbc:postgresql://localhost:5432/invoiceguard
DB_USERNAME=postgres
DB_PASSWORD=<your-database-password>

**2. Backend**

Open the `backend` folder as a Maven project in IntelliJ IDEA.

Configure the Gemini API key for the Extraction Service:

GEMINI_API_KEY=<your-gemini-api-key>

Start the four Spring Boot applications:

- `ApiGatewayApplication` – port 8080
- `InvoiceGuardApplication` – port 8081
- `ExtractionServiceApplication` – port 8082
- `ValidationServiceApplication` – port 8083

**3. Frontend**

```bash
cd frontend
npm install
npm run dev
```

Open `http://localhost:5173`.

The Vite development server proxies `/api` requests to the API Gateway at `http://localhost:8080`.

**4. Health Check**

Open `http://localhost:8080/api/health` to check API availability.

Swagger documentation is available at:

`http://localhost:8081/swagger-ui/index.html`

### Architecture

The backend consists of four independently runnable Spring Boot services:

| Service | Local port | Responsibility |
|---|---:|---|
| API Gateway | 8080 | Frontend API entry point |
| Invoice Service | 8081 | Uploads, invoice records, decisions, audit history |
| Extraction Service | 8082 | AI-powered document extraction |
| Validation Service | 8083 | Deterministic invoice validation |

The React frontend runs on port 5173 and sends API requests through the gateway.

### Project Structure

```text
InvoiceGuard/
├── backend/
│   ├── api-gateway/
│   ├── invoice-service/
│   ├── extraction-service/
│   ├── validation-service/
│   └── pom.xml
├── frontend/
├── docs/
│   ├── QUESTIONS_AND_ASSUMPTIONS.md
│   └── VERIFICATION_LOG.md

```

### Tests

Backend tests can be run through IntelliJ IDEA's Maven panel using the `test` lifecycle.

Frontend tests:

```bash
cd frontend
npm test
```

### Validation Outcomes

| Status | Meaning |
|---|---|
| GREEN | No validation issues detected; clerk approval is still required. |
| AMBER | Missing or uncertain information; manual review is required. |
| RED | Critical issue detected; invoice must not be approved. |

These statuses help clerks prioritize invoices requiring attention. They do not replace human approval.

## Known Limitations

- Extraction accuracy depends on document quality and the AI model's output.
- Incomplete or uncertain extraction requires human review.
- Duplicate detection is limited to records available in the application's database.
- External accounting, purchase-order, and supplier-master integrations are not implemented.
- Authentication and role-based access control are not included in this prototype.
- Uploaded files currently use application filesystem storage in the local setup.
  
## How I Checked It Works

I tested multiple sample documents, including valid invoices, duplicate invoices, an invoice with an incorrect total, a resume PDF, and an invoice with missing tax information.

I compared extracted values against the original documents and checked validation results through the application, Swagger API responses, and PostgreSQL records. I also verified the clerk rejection workflow and audit-history persistence.

Detailed scenarios, expected results, actual results, and verification methods are documented in `docs/VERIFICATION_LOG.md`.

## AI Tools & Human Oversight

- **Google Gemini:** Integrated into the Extraction Service for invoice document extraction. I also used Gemini to generate sample invoice documents for testing.
- **ChatGPT:** Used for implementation guidance, debugging, and documentation support.

I reviewed the generated sample invoices and compared the application's extracted values with the original document contents. I also verified the results through the application, Swagger API responses, and PostgreSQL records.

AI-generated suggestions were reviewed and tested before being incorporated. Business-critical validation and approval restrictions are handled through Java code, with final decisions remaining under human control.

## What I'd Do Next With More Time

- Integrate purchase orders and supplier master data.
- Add authentication and role-based access control.
- Introduce configurable validation rules and rounding tolerances.
- Improve extraction reliability for low-quality scans.
- Implement secure document storage and retention policies.
- Add automated end-to-end tests and production monitoring.

## Demo

[InvoiceGuard – Project Demo](https://drive.google.com/file/d/1ObqTWib30Ak7JfKXTcsH264E9zM5gA8y/view?usp=drive_link)
