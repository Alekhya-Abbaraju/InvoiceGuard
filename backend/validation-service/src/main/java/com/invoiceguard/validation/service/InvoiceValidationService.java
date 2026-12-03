
package com.invoiceguard.validation.service;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
public class InvoiceValidationService {

    public ValidationResult validate(
            String documentType,
            String vendor,
            String invoiceNumber,
            String invoiceDate,
            BigDecimal subtotal,
            BigDecimal tax,
            BigDecimal total,
            boolean duplicate,
            double confidence) {
        List<String> flags = new ArrayList<>();
        String status = "GREEN";
        if (documentType == null || !"INVOICE".equalsIgnoreCase(documentType.trim())) {
            flags.add("Invalid document type: " + documentType
                    + ". Only supplier invoices are accepted.");
            return new ValidationResult("RED", flags);
        }
        if (duplicate) {
            flags.add("Duplicate invoice detected");
            status = "RED";
        }
        if (vendor == null || vendor.isBlank()) {
            flags.add("Vendor is missing");
            if (!"RED".equals(status)) status = "AMBER";
        }

        if (invoiceNumber == null || invoiceNumber.isBlank()) {
            flags.add("Invoice number is missing");
            if (!"RED".equals(status)) status = "AMBER";
        }

        if (invoiceDate == null || invoiceDate.isBlank()) {
            flags.add("Invoice date is missing");
            if (!"RED".equals(status)) status = "AMBER";
        }

        if (subtotal == null || tax == null || total == null) {
            flags.add("Invoice amount fields are incomplete");
            if (!"RED".equals(status)) status = "AMBER";
        } else if (subtotal.add(tax).compareTo(total) != 0) {
            flags.add("Subtotal plus tax does not equal total");
            status = "RED";
        }

        if (confidence < 0.80) {
            flags.add("Low extraction confidence");
            if (!"RED".equals(status)) status = "AMBER";
        }

        return new ValidationResult(status, flags);
    }

    public record ValidationResult(
            String status,
            List<String> flags) {
    }
}
