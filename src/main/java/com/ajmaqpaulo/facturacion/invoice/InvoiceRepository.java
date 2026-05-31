package com.ajmaqpaulo.facturacion.invoice;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface InvoiceRepository extends JpaRepository<Invoice, UUID> {

    Optional<Invoice> findByNitAndCorrelative(String nit, long correlative);

    @Query("SELECT COALESCE(MAX(i.correlative), 0) FROM Invoice i WHERE i.nit = :nit")
    long maxCorrelativeFor(@Param("nit") String nit);

    Page<Invoice> findAllByOrderByIssuedAtDesc(Pageable p);

    Page<Invoice> findAllByStatusOrderByIssuedAtDesc(InvoiceStatus status, Pageable p);
}
