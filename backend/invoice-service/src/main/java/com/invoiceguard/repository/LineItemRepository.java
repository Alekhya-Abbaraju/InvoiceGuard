
package com.invoiceguard.repository;

import com.invoiceguard.entity.LineItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LineItemRepository extends JpaRepository<LineItem, Long> {

    List<LineItem> findByInvoiceIdOrderByLineNoAsc(Long invoiceId);

    void deleteByInvoiceId(Long invoiceId);
}
