package com.ajmaqpaulo.facturacion.invoice;

import com.ajmaqpaulo.facturacion.generated.InvoiceLine;
import com.ajmaqpaulo.facturacion.generated.ObjectFactory;
import org.springframework.stereotype.Component;

import jakarta.xml.bind.DatatypeConverter;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.GregorianCalendar;

import javax.xml.datatype.DatatypeFactory;
import javax.xml.datatype.XMLGregorianCalendar;

/**
 * Converts JPA entities to the JAXB types generated from facturacion.xsd.
 * The XSD is the contract; this is the single place where we translate
 * between the contract types and our domain model.
 */
@Component
public class InvoiceMapper {

    private final ObjectFactory of = new ObjectFactory();
    private final DatatypeFactory dtf;

    public InvoiceMapper() {
        try { this.dtf = DatatypeFactory.newInstance(); }
        catch (Exception e) { throw new IllegalStateException(e); }
    }

    public com.ajmaqpaulo.facturacion.generated.Invoice toJaxb(Invoice src) {
        var dst = of.createInvoice();
        dst.setId(src.getId().toString());
        dst.setNit(src.getNit());
        dst.setCorrelative(src.getCorrelative());
        dst.setCustomerName(src.getCustomerName());
        dst.setStatus(com.ajmaqpaulo.facturacion.generated.InvoiceStatus.fromValue(src.getStatus().name()));
        dst.setIssuedAt(toXml(src.getIssuedAt()));
        if (src.getVoidedAt() != null) dst.setVoidedAt(toXml(src.getVoidedAt()));
        dst.setTotalAmount(src.getTotalAmount());

        var lines = of.createInvoiceLines();
        for (var l : src.getLines()) {
            InvoiceLine xl = of.createInvoiceLine();
            xl.setLineNumber(l.getLineNumber());
            xl.setDescription(l.getDescription());
            xl.setQuantity(java.math.BigInteger.valueOf(l.getQuantity()));
            xl.setUnitPrice(l.getUnitPrice());
            xl.setLineTotal(l.getLineTotal());
            lines.getLine().add(xl);
        }
        dst.setLines(lines);
        return dst;
    }

    private XMLGregorianCalendar toXml(OffsetDateTime odt) {
        var cal = GregorianCalendar.from(odt.withOffsetSameInstant(ZoneOffset.UTC).toZonedDateTime());
        return dtf.newXMLGregorianCalendar(cal);
    }
}
