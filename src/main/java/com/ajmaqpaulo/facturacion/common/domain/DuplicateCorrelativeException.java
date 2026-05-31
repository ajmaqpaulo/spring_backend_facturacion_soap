package com.ajmaqpaulo.facturacion.common.domain;

public class DuplicateCorrelativeException extends DomainException {
    public DuplicateCorrelativeException(String nit, long correlative) {
        super("DUPLICATE_CORRELATIVE",
                "Correlative %d already exists for NIT %s".formatted(correlative, nit));
    }
}
