package com.ajmaqpaulo.facturacion.invoice;

import com.ajmaqpaulo.facturacion.common.domain.AnulacionNoPermitidaException;
import com.ajmaqpaulo.facturacion.common.domain.DuplicateCorrelativeException;
import com.ajmaqpaulo.facturacion.common.domain.InvoiceNotFoundException;
import com.ajmaqpaulo.facturacion.common.domain.ValidationFailedException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Business rules for invoice operations. Persistent storage details live in
 * the repository; SOAP wiring lives in the endpoint. Both depend on this
 * service, not on each other.
 */
@Service
public class InvoiceService {
    private static final Duration ANULACION_WINDOW = Duration.ofHours(24);

    private final InvoiceRepository repo;

    public InvoiceService(InvoiceRepository repo) { this.repo = repo; }

    @Transactional
    public Invoice crear(String nit, String customerName, List<NewLine> lines) {
        if (nit == null || !nit.matches("[0-9]{6,15}")) {
            throw new ValidationFailedException("nit must be 6..15 digits");
        }
        if (customerName == null || customerName.isBlank()) {
            throw new ValidationFailedException("customerName is required");
        }
        if (lines == null || lines.isEmpty()) {
            throw new ValidationFailedException("at least one line is required");
        }

        long nextCorrelative = repo.maxCorrelativeFor(nit) + 1;

        var now = OffsetDateTime.now();
        var invoice = new Invoice(UUID.randomUUID(), nit, nextCorrelative, customerName.trim(),
                InvoiceStatus.EMITIDA, now, BigDecimal.ZERO);

        BigDecimal total = BigDecimal.ZERO;
        int n = 1;
        for (var l : lines) {
            if (l.description() == null || l.description().isBlank()) {
                throw new ValidationFailedException("line description is required");
            }
            if (l.quantity() <= 0) {
                throw new ValidationFailedException("line quantity must be positive");
            }
            if (l.unitPrice() == null || l.unitPrice().signum() < 0) {
                throw new ValidationFailedException("line unitPrice must be non-negative");
            }
            var line = new InvoiceLine(UUID.randomUUID(), n++, l.description().trim(),
                    l.quantity(), l.unitPrice());
            invoice.addLine(line);
            total = total.add(line.getLineTotal());
        }
        invoice.setTotalAmount(total);

        try {
            return repo.save(invoice);
        } catch (org.springframework.dao.DataIntegrityViolationException ex) {
            throw new DuplicateCorrelativeException(nit, nextCorrelative);
        }
    }

    @Transactional(readOnly = true)
    public Invoice consultarPorId(UUID id) {
        return repo.findById(id)
                .orElseThrow(() -> new InvoiceNotFoundException(id.toString()));
    }

    @Transactional(readOnly = true)
    public Invoice consultarPorNitCorrelativo(String nit, long correlative) {
        return repo.findByNitAndCorrelative(nit, correlative)
                .orElseThrow(() -> new InvoiceNotFoundException(nit + "/" + correlative));
    }

    @Transactional
    public Invoice anular(UUID id, String reason) {
        var invoice = consultarPorId(id);

        if (invoice.getStatus() != InvoiceStatus.EMITIDA) {
            throw new AnulacionNoPermitidaException(
                    "Only EMITIDA invoices can be voided, found " + invoice.getStatus());
        }
        var age = Duration.between(invoice.getIssuedAt(), OffsetDateTime.now());
        if (age.compareTo(ANULACION_WINDOW) > 0) {
            throw new AnulacionNoPermitidaException(
                    "Voiding window of " + ANULACION_WINDOW.toHours() + "h has expired");
        }
        if (reason == null || reason.isBlank()) {
            throw new ValidationFailedException("reason is required for anulacion");
        }
        invoice.setStatus(InvoiceStatus.ANULADA);
        invoice.setVoidedAt(OffsetDateTime.now());
        return invoice;
    }

    @Transactional(readOnly = true)
    public Page<Invoice> listar(int pageNumber, int pageSize, InvoiceStatus status) {
        var pageable = PageRequest.of(Math.max(0, pageNumber - 1), Math.max(1, Math.min(100, pageSize)));
        return status == null
                ? repo.findAllByOrderByIssuedAtDesc(pageable)
                : repo.findAllByStatusOrderByIssuedAtDesc(status, pageable);
    }

    public record NewLine(String description, int quantity, BigDecimal unitPrice) { }
}
