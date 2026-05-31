package com.ajmaqpaulo.facturacion.common.domain;

/**
 * Thrown when an invoice cannot be voided: status != EMITIDA, or
 * voiding window (24h since issuedAt) has expired.
 */
public class AnulacionNoPermitidaException extends DomainException {
    public AnulacionNoPermitidaException(String detail) {
        super("ANULACION_NO_PERMITIDA", detail);
    }
}
