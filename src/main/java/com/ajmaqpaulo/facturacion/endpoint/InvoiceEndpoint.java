package com.ajmaqpaulo.facturacion.endpoint;

import com.ajmaqpaulo.facturacion.common.domain.InvoiceNotFoundException;
import com.ajmaqpaulo.facturacion.generated.*;
import com.ajmaqpaulo.facturacion.invoice.InvoiceMapper;
import com.ajmaqpaulo.facturacion.invoice.InvoiceService;
import com.ajmaqpaulo.facturacion.invoice.InvoiceStatus;
import org.springframework.ws.server.endpoint.annotation.Endpoint;
import org.springframework.ws.server.endpoint.annotation.PayloadRoot;
import org.springframework.ws.server.endpoint.annotation.RequestPayload;
import org.springframework.ws.server.endpoint.annotation.ResponsePayload;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Single SOAP endpoint per service per the Spring-WS convention. @PayloadRoot
 * dispatches by the QName of the root element of the SOAP body, so the four
 * operations live in four methods rather than four endpoint beans.
 */
@Endpoint
public class InvoiceEndpoint {

    private static final String NS = "http://ajmaqpaulo.com/facturacion/schema";

    private final InvoiceService service;
    private final InvoiceMapper mapper;
    private final ObjectFactory of = new ObjectFactory();

    public InvoiceEndpoint(InvoiceService service, InvoiceMapper mapper) {
        this.service = service;
        this.mapper = mapper;
    }

    @PayloadRoot(namespace = NS, localPart = "CrearFacturaRequest")
    @ResponsePayload
    public CrearFacturaResponse crear(@RequestPayload CrearFacturaRequest req) {
        List<InvoiceService.NewLine> lines = new ArrayList<>();
        for (var l : req.getLines().getLine()) {
            lines.add(new InvoiceService.NewLine(
                    l.getDescription(),
                    l.getQuantity().intValue(),
                    l.getUnitPrice() != null ? l.getUnitPrice() : BigDecimal.ZERO));
        }
        var created = service.crear(req.getNit(), req.getCustomerName(), lines);
        var resp = of.createCrearFacturaResponse();
        resp.setInvoice(mapper.toJaxb(created));
        return resp;
    }

    @PayloadRoot(namespace = NS, localPart = "ConsultarFacturaRequest")
    @ResponsePayload
    public ConsultarFacturaResponse consultar(@RequestPayload ConsultarFacturaRequest req) {
        com.ajmaqpaulo.facturacion.invoice.Invoice found;
        if (req.getId() != null) {
            try {
                found = service.consultarPorId(UUID.fromString(req.getId()));
            } catch (IllegalArgumentException badUuid) {
                throw new InvoiceNotFoundException(req.getId());
            }
        } else {
            found = service.consultarPorNitCorrelativo(req.getNit(), req.getCorrelative());
        }
        var resp = of.createConsultarFacturaResponse();
        resp.setInvoice(mapper.toJaxb(found));
        return resp;
    }

    @PayloadRoot(namespace = NS, localPart = "AnularFacturaRequest")
    @ResponsePayload
    public AnularFacturaResponse anular(@RequestPayload AnularFacturaRequest req) {
        UUID id;
        try { id = UUID.fromString(req.getId()); }
        catch (IllegalArgumentException ex) { throw new InvoiceNotFoundException(req.getId()); }

        var voided = service.anular(id, req.getReason());
        var resp = of.createAnularFacturaResponse();
        resp.setInvoice(mapper.toJaxb(voided));
        return resp;
    }

    @PayloadRoot(namespace = NS, localPart = "ListarFacturasRequest")
    @ResponsePayload
    public ListarFacturasResponse listar(@RequestPayload ListarFacturasRequest req) {
        InvoiceStatus statusFilter = req.getStatus() == null
                ? null
                : InvoiceStatus.valueOf(req.getStatus().value());
        var page = service.listar(req.getPageNumber().intValue(), req.getPageSize(), statusFilter);

        var resp = of.createListarFacturasResponse();
        resp.setTotalCount(page.getTotalElements());
        resp.setPageNumber(req.getPageNumber().longValue());
        resp.setPageSize(req.getPageSize());
        var list = of.createListarFacturasResponseInvoices();
        for (var inv : page.getContent()) {
            list.getInvoice().add(mapper.toJaxb(inv));
        }
        resp.setInvoices(list);
        return resp;
    }
}
