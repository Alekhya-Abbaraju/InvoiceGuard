-- InvoiceGuard initial schema.
-- Money columns are NUMERIC (never floating point). Statuses are constrained so bad values cannot be stored.

CREATE TABLE invoice (
    id              BIGSERIAL     PRIMARY KEY,
    file_name       VARCHAR(255)  NOT NULL,
    file_hash       VARCHAR(64)   NOT NULL,
    stored_path     VARCHAR(500),
    document_type   VARCHAR(20)   NOT NULL DEFAULT 'INVOICE',
    vendor          VARCHAR(255),
    vendor_key      VARCHAR(255),
    invoice_number  VARCHAR(100),
    number_key      VARCHAR(100),
    invoice_date    DATE,
    due_date        DATE,
    currency        VARCHAR(3),
    subtotal        NUMERIC(14,2),
    tax             NUMERIC(14,2),
    total           NUMERIC(14,2),
    bank_account    VARCHAR(64),
    po_number       VARCHAR(100),
    evidence        JSONB,
    confidence      JSONB,
    status          VARCHAR(10)   NOT NULL DEFAULT 'AMBER',
    decision        VARCHAR(20)   NOT NULL DEFAULT 'PENDING',
    decision_note   TEXT,
    decided_at      TIMESTAMPTZ,
    created_at      TIMESTAMPTZ   NOT NULL DEFAULT now(),
    updated_at      TIMESTAMPTZ   NOT NULL DEFAULT now(),
    CONSTRAINT ck_invoice_document_type CHECK (document_type IN ('INVOICE', 'CREDIT_NOTE')),
    CONSTRAINT ck_invoice_status        CHECK (status IN ('GREEN', 'AMBER', 'RED')),
    CONSTRAINT ck_invoice_decision      CHECK (decision IN ('PENDING', 'APPROVED', 'NEEDS_REVIEW', 'REJECTED'))
);

CREATE INDEX ix_invoice_file_hash     ON invoice (file_hash);
CREATE INDEX ix_invoice_vendor_number ON invoice (vendor_key, number_key);
CREATE INDEX ix_invoice_vendor_total  ON invoice (vendor_key, total);
CREATE INDEX ix_invoice_status        ON invoice (status);
CREATE INDEX ix_invoice_created_at    ON invoice (created_at);

CREATE TABLE line_item (
    id          BIGSERIAL     PRIMARY KEY,
    invoice_id  BIGINT        NOT NULL REFERENCES invoice (id) ON DELETE CASCADE,
    line_no     INTEGER       NOT NULL,
    description TEXT,
    quantity    NUMERIC(14,4),
    unit_price  NUMERIC(14,4),
    line_total  NUMERIC(14,2)
);

CREATE INDEX ix_line_item_invoice ON line_item (invoice_id);

CREATE TABLE validation_flag (
    id          BIGSERIAL     PRIMARY KEY,
    invoice_id  BIGINT        NOT NULL REFERENCES invoice (id) ON DELETE CASCADE,
    severity    VARCHAR(10)   NOT NULL,
    category    VARCHAR(30)   NOT NULL,
    field       VARCHAR(50),
    message     TEXT          NOT NULL,
    created_at  TIMESTAMPTZ   NOT NULL DEFAULT now(),
    CONSTRAINT ck_flag_severity CHECK (severity IN ('RED', 'AMBER'))
);

CREATE INDEX ix_validation_flag_invoice ON validation_flag (invoice_id);

CREATE TABLE audit_event (
    id          BIGSERIAL     PRIMARY KEY,
    invoice_id  BIGINT        NOT NULL REFERENCES invoice (id) ON DELETE CASCADE,
    action      VARCHAR(40)   NOT NULL,
    field       VARCHAR(50),
    old_value   TEXT,
    new_value   TEXT,
    actor       VARCHAR(100)  NOT NULL DEFAULT 'clerk',
    note        TEXT,
    created_at  TIMESTAMPTZ   NOT NULL DEFAULT now()
);

CREATE INDEX ix_audit_event_invoice ON audit_event (invoice_id, created_at);
