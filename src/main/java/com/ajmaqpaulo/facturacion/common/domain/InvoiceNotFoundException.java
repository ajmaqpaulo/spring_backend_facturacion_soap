package com.ajmaqpaulo.facturacion.common.domain;

public class InvoiceNotFoundException extends DomainException {
    public InvoiceNotFoundException(String key) {
        super("INVOICE_NOT_FOUND", "Invoice not found: " + key);
    }
}
