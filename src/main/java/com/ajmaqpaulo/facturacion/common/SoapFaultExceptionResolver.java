package com.ajmaqpaulo.facturacion.common;

import com.ajmaqpaulo.facturacion.common.domain.DomainException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ws.soap.server.endpoint.AbstractSoapFaultDefinitionExceptionResolver;
import org.springframework.ws.soap.server.endpoint.SoapFaultDefinition;
import org.springframework.stereotype.Component;

/**
 * Maps DomainException subclasses to SOAP Faults whose faultstring carries a
 * stable string the client can switch on (e.g. "[INVOICE_NOT_FOUND] message").
 * The faultcode itself stays as the generic Client/Server SOAP code; the stable
 * domain code is encoded in the faultstring as "[CODE] message".
 */
@Component
public class SoapFaultExceptionResolver extends AbstractSoapFaultDefinitionExceptionResolver {

    private static final Logger log = LoggerFactory.getLogger(SoapFaultExceptionResolver.class);

    @Override
    protected SoapFaultDefinition getFaultDefinition(Object endpoint, Exception ex) {
        var def = new SoapFaultDefinition();
        if (ex instanceof DomainException de) {
            def.setFaultCode(SoapFaultDefinition.CLIENT);
            def.setFaultStringOrReason("[" + de.getFaultCode() + "] " + de.getMessage());
        } else {
            def.setFaultCode(SoapFaultDefinition.SERVER);
            def.setFaultStringOrReason(ex.getMessage() != null ? ex.getMessage() : "Internal error");
        }
        return def;
    }
}
