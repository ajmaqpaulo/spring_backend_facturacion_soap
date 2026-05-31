package com.ajmaqpaulo.facturacion.common.domain;

public class ValidationFailedException extends DomainException {
    public ValidationFailedException(String detail) {
        super("VALIDATION_FAILED", detail);
    }
}
