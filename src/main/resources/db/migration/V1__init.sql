CREATE TABLE IF NOT EXISTS invoices (
    id              UUID PRIMARY KEY,
    nit             VARCHAR(15)  NOT NULL,
    correlative     BIGINT       NOT NULL,
    customer_name   VARCHAR(200) NOT NULL,
    status          VARCHAR(20)  NOT NULL,
    issued_at       TIMESTAMPTZ  NOT NULL,
    voided_at       TIMESTAMPTZ,
    total_amount    NUMERIC(18, 2) NOT NULL,
    CONSTRAINT uk_invoices_nit_corr UNIQUE (nit, correlative)
);

CREATE INDEX IF NOT EXISTS ix_invoices_issued_at ON invoices(issued_at DESC);
CREATE INDEX IF NOT EXISTS ix_invoices_status    ON invoices(status);

CREATE TABLE IF NOT EXISTS invoice_lines (
    id            UUID PRIMARY KEY,
    invoice_id    UUID         NOT NULL REFERENCES invoices(id) ON DELETE CASCADE,
    line_number   INT          NOT NULL,
    description   VARCHAR(500) NOT NULL,
    quantity      INT          NOT NULL CHECK (quantity > 0),
    unit_price    NUMERIC(18, 2) NOT NULL CHECK (unit_price >= 0),
    line_total    NUMERIC(18, 2) NOT NULL,
    CONSTRAINT uk_invoice_lines_invoice_line UNIQUE (invoice_id, line_number)
);

CREATE INDEX IF NOT EXISTS ix_invoice_lines_invoice ON invoice_lines(invoice_id);
