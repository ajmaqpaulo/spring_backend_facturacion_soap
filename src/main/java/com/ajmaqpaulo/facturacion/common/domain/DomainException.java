package com.ajmaqpaulo.facturacion.common.domain;

/**
 * Base for business-rule violations. Maps to a SOAP Fault with a stable
 * faultcode string the client can switch on (e.g. tns:INVOICE_NOT_FOUND).
 */
public abstract class DomainException extends RuntimeException {
    private final String faultCode;

    protected DomainException(String faultCode, String message) {
        super(message);
        this.faultCode = faultCode;
    }

    public String getFaultCode() { return faultCode; }
}
