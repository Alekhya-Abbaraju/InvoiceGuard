
package com.invoiceguard.validation.controller;

import com.invoiceguard.validation.service.InvoiceValidationService;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Map;

@RestController
@RequestMapping("/api/validation")
public class ValidationController {
    private final InvoiceValidationService validationService;
    public ValidationController(InvoiceValidationService validationService) {
        this.validationService = validationService;
    }
    @PostMapping("/validate")
    public InvoiceValidationService.ValidationResult validate(
            @RequestBody Map<String, Object> request) {

        return validationService.validate(
                (String) request.get("documentType"),
                (String) request.get("vendor"),
                (String) request.get("invoiceNumber"),
                (String) request.get("invoiceDate"),
                getDecimalOrNull(request, "subtotal"),
                getDecimalOrNull(request, "tax"),
                getDecimalOrNull(request, "total"),
                Boolean.TRUE.equals(request.get("duplicate")),
                Double.parseDouble(request.get("confidence").toString())
        );
    }
    private BigDecimal getDecimalOrNull(
            Map<String, Object> request, String field) {
        Object value = request.get(field);
        if (value == null) {
            return null;
        }
        return new BigDecimal(value.toString());
    }
}