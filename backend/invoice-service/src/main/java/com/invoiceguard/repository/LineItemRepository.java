
package com.invoiceguard.repository;

import com.invoiceguard.entity.LineItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

@Repository
public interface LineItemRepository extends JpaRepository<LineItem, Long> {

    List<LineItem> findByInvoiceIdOrderByLineNoAsc(Long invoiceId);
    @Modifying
    @Query("DELETE FROM LineItem l WHERE l.invoiceId = :invoiceId")
    void deleteByInvoiceId(@Param("invoiceId") Long invoiceId);

}
