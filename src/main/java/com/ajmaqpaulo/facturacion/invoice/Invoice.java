package com.ajmaqpaulo.facturacion.invoice;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(
    name = "invoices",
    uniqueConstraints = @UniqueConstraint(name = "uk_invoices_nit_corr", columnNames = { "nit", "correlative" })
)
public class Invoice {

    @Id
    private UUID id;

    @Column(nullable = false, length = 15)
    private String nit;

    @Column(nullable = false)
    private long correlative;

    @Column(name = "customer_name", nullable = false, length = 200)
    private String customerName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private InvoiceStatus status;

    @Column(name = "issued_at", nullable = false)
    private OffsetDateTime issuedAt;

    @Column(name = "voided_at")
    private OffsetDateTime voidedAt;

    @Column(name = "total_amount", nullable = false, precision = 18, scale = 2)
    private BigDecimal totalAmount;

    @OneToMany(mappedBy = "invoice", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @OrderBy("lineNumber ASC")
    private List<InvoiceLine> lines = new ArrayList<>();

    protected Invoice() { }

    public Invoice(UUID id, String nit, long correlative, String customerName,
                   InvoiceStatus status, OffsetDateTime issuedAt, BigDecimal totalAmount) {
        this.id = id;
        this.nit = nit;
        this.correlative = correlative;
        this.customerName = customerName;
        this.status = status;
        this.issuedAt = issuedAt;
        this.totalAmount = totalAmount;
    }

    public void addLine(InvoiceLine line) {
        line.setInvoice(this);
        this.lines.add(line);
    }

    // getters / setters
    public UUID getId() { return id; }
    public String getNit() { return nit; }
    public long getCorrelative() { return correlative; }
    public String getCustomerName() { return customerName; }
    public InvoiceStatus getStatus() { return status; }
    public OffsetDateTime getIssuedAt() { return issuedAt; }
    public OffsetDateTime getVoidedAt() { return voidedAt; }
    public BigDecimal getTotalAmount() { return totalAmount; }
    public List<InvoiceLine> getLines() { return lines; }

    public void setStatus(InvoiceStatus s) { this.status = s; }
    public void setVoidedAt(OffsetDateTime v) { this.voidedAt = v; }
    public void setTotalAmount(BigDecimal t) { this.totalAmount = t; }
}
