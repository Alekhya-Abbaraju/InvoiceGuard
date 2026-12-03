# InvoiceGuard

AI-assisted invoice verification and duplicate payment prevention for accounts-payable teams.

InvoiceGuard extracts information from uploaded invoice documents, applies deterministic validation rules, identifies duplicates, and helps clerks review invoices before making a decision.

**Core safety principle:** AI extracts data; Java code validates it; a human clerk makes the final decision. InvoiceGuard does not initiate or make payments.

## Features

- Upload PDF and image invoices.
- Extract vendor details, invoice number, dates, totals, and line items using Gemini.
- Classify documents to distinguish invoices from receipts, credit notes, resumes, contracts, and unrelated documents.
- Validate required fields and arithmetic consistency.
- Detect duplicate invoices using file hashes and normalized vendor/invoice-number matching.
- Assign GREEN, AMBER, or RED validation statuses.
- Review extracted invoice details and validation flags.
- Record clerk decisions and maintain an audit history.
- View invoice summaries and uploaded invoice history.

## Technology Stack

**Backend**
- Java 21, Spring Boot 3.5
- Spring Data JPA, Hibernate
- PostgreSQL and Flyway
- Spring Cloud Gateway
- REST APIs
- Gemini API for document extraction

**Frontend**
- React 18, JavaScript, Vite
- Tailwind CSS
- React Router
- Axios
- TanStack Query
- Lucide React

## Architecture

The backend consists of four independently runnable Spring Boot services:

| Service | Local port | Responsibility |
|---|---:|---|
| API Gateway | 8080 | Frontend API entry point |
| Invoice Service | 8081 | Uploads, invoice records, decisions, audit history |
| Extraction Service | 8082 | AI-powered document extraction |
| Validation Service | 8083 | Deterministic invoice validation |

The React frontend runs on port 5173 and sends API requests through the gateway.

## Validation Rules

| Status | Meaning |
|---|---|
| GREEN | No validation issues detected; clerk approval is still required |
| AMBER | Missing or uncertain information; manual review required |
| RED | Critical issue detected; invoice must not be approved |

Examples of validation checks include duplicate detection, missing required fields, arithmetic mismatches, low extraction confidence, and invalid document types.

The application uses decimal arithmetic with Java `BigDecimal` for monetary calculations. It does not assume a fixed tax rate.

## Project Structure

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
└── sample-invoices/
```

## Prerequisites

- JDK 21
- IntelliJ IDEA (or another Java IDE)
- Node.js and npm
- PostgreSQL
- Gemini API key

## Local Setup

### 1. Database

Create a PostgreSQL database named `invoiceguard`.

Configure the invoice service with these environment variables:

```text
DB_URL=jdbc:postgresql://localhost:5432/invoiceguard
DB_USERNAME=postgres
DB_PASSWORD=<your-database-password>
```

Flyway runs the database migration when the invoice service starts.

### 2. Backend

Open the `backend` folder as a Maven project in IntelliJ IDEA.

Configure the environment variables for the relevant run configurations:

**Invoice Service**
```text
DB_URL=jdbc:postgresql://localhost:5432/invoiceguard
DB_USERNAME=postgres
DB_PASSWORD=<your-database-password>
```

**Extraction Service**
```text
GEMINI_API_KEY=<your-gemini-api-key>
```

Start the four application classes:

- `ApiGatewayApplication` — port 8080
- `InvoiceGuardApplication` — port 8081
- `ExtractionServiceApplication` — port 8082
- `ValidationServiceApplication` — port 8083

Do not commit API keys or database passwords.

### 3. Frontend

```powershell
cd frontend
npm install
npm run dev
```

Open [http://localhost:5173](http://localhost:5173).

The Vite development server proxies `/api` requests to the API Gateway at `http://localhost:8080`.

### 4. Health Check

Open [http://localhost:8080/api/health](http://localhost:8080/api/health) to check API availability.

API documentation is available through the Invoice Service Swagger UI when enabled:

`http://localhost:8081/swagger-ui/index.html`

## Tests

Backend tests can be run from IntelliJ IDEA's Maven panel using the `test` lifecycle.

Frontend tests:

```powershell
cd frontend
npm test
```

## Documentation

- `docs/QUESTIONS_AND_ASSUMPTIONS.md` — assumptions and design decisions.
- `docs/VERIFICATION_LOG.md` — test scenarios and verification results.

## Known Limitations

- Extraction accuracy depends on document quality and the AI model's output.
- Uncertain or incomplete extraction results require human review.
- Uploaded files are stored on the application filesystem in the current local setup.
- The application is a verification and review tool; it does not execute payments.

## Responsible AI Usage

AI is used to extract structured information from invoice documents. Business rules, duplicate checks, validation status, and approval restrictions are implemented in Java. AI-generated values are treated as untrusted input and must pass deterministic validation.

## AI Usage Disclosure

### AI Integration
- **Google Gemini API:** Used in the extraction service to process uploaded invoice documents and extract structured information, including vendor details, invoice numbers, dates, line items, amounts, and document type.
- **Java validation services:** Apply deterministic business rules to verify required fields, amount consistency, duplicate invoices, and document types. AI does not make the final approval decision.

### AI-Assisted Development
- **ChatGPT:** Used as a development assistant for implementation guidance, debugging, code explanations, and documentation support.
- AI-generated suggestions were reviewed, tested, and adapted to the application's requirements.

### Human Oversight
InvoiceGuard does not automatically approve or pay invoices. A human clerk reviews the validation results and makes the final decision.