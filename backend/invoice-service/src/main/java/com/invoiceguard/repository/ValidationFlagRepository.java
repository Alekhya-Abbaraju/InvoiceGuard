package com.invoiceguard.repository;

import com.invoiceguard.entity.ValidationFlag;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import org.springframework.transaction.annotation.Transactional;
@Repository
public interface ValidationFlagRepository
        extends JpaRepository<ValidationFlag, Long> {
    @Transactional
    void deleteByInvoiceId(Long invoiceId);
    List<ValidationFlag> findByInvoiceId(Long invoiceId);
}
