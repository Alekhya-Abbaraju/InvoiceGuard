
package com.invoiceguard.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.invoiceguard.client.ExtractionClient;
import com.invoiceguard.entity.Invoice;
import com.invoiceguard.entity.LineItem;
import com.invoiceguard.entity.ValidationFlag;
import com.invoiceguard.repository.InvoiceRepository;
import com.invoiceguard.repository.LineItemRepository;
import com.invoiceguard.storage.InvoiceStorageService;
import io.swagger.v3.core.util.Json;
import org.springframework.stereotype.Service;
import com.invoiceguard.client.ValidationClient;
import com.invoiceguard.repository.ValidationFlagRepository;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import com.invoiceguard.repository.AuditEventRepository;
import java.util.Optional;
import com.invoiceguard.entity.AuditEvent;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;

@Service
public class InvoiceService {

    private final InvoiceRepository invoiceRepository;
    private final InvoiceStorageService storageService;
    private final ExtractionClient extractionClient;
    private final ValidationClient validationClient;
    private final ValidationFlagRepository validationFlagRepository;
    private final LineItemRepository lineItemRepository;
    private final AuditEventRepository auditEventRepository;
    public InvoiceService(
            InvoiceRepository invoiceRepository,
            InvoiceStorageService storageService,
            ExtractionClient extractionClient,
            ValidationClient validationClient,
            ValidationFlagRepository validationFlagRepository,
            AuditEventRepository auditEventRepository,
            LineItemRepository lineItemRepository) {

        this.invoiceRepository = invoiceRepository;
        this.storageService = storageService;
        this.extractionClient = extractionClient;
        this.validationClient=validationClient;
        this.validationFlagRepository=validationFlagRepository;
        this.lineItemRepository=lineItemRepository;
        this.auditEventRepository=auditEventRepository;
    }

    public Invoice saveInvoice(Invoice invoice) {
        return invoiceRepository.save(invoice);
    }

    public Optional<Invoice> getInvoiceById(Long id) {
        return invoiceRepository.findById(id);
    }

    public List<Invoice> getAllInvoices() {
        return invoiceRepository.findAll();
    }

    public Optional<Invoice> findByFileHash(String fileHash) {
        return invoiceRepository.findByFileHash(fileHash);
    }

    public List<Invoice> findDuplicate(
            String vendorKey, String numberKey) {
        return invoiceRepository.findByVendorKeyAndNumberKey(
                vendorKey, numberKey);
    }

    public Invoice createUploadedInvoice(
            String fileName,
            String fileHash,
            String storedPath) {

        if (invoiceRepository.findByFileHash(fileHash).isPresent()) {
            throw new IllegalArgumentException(
                    "This invoice file has already been uploaded");
        }

        Invoice invoice = new Invoice();
        invoice.setFileName(fileName);
        invoice.setFileHash(fileHash);
        invoice.setStoredPath(storedPath);
        invoice.setDocumentType("INVOICE");
        invoice.setStatus("AMBER");
        invoice.setDecision("PENDING");

        return invoiceRepository.save(invoice);
    }

    @Transactional
    public JsonNode extractInvoice(Long invoiceId) throws IOException {
        Invoice invoice = invoiceRepository.findById(invoiceId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Invoice not found"));
        Path filePath = storageService.getFilePath(
                invoice.getStoredPath());
        JsonNode res=extractionClient.extractInvoice(filePath);
        String documentType = res.path("documentType")
                .asText("OTHER")
                .toUpperCase()
                .trim();
        invoice.setDocumentType(documentType);
        invoice.setVendor(res.path("vendor").asText(null));
        invoice.setInvoiceNumber(res.path("invoiceNumber").asText(null));
        String vendorKey=res.path("vendor").asText("").toUpperCase()
                .replaceAll("[^A-Z0-9]","");
        String numberKey=res.path("invoiceNumber").asText("").toUpperCase()
                .replaceAll("[^A-Z0-9]","");
        invoice.setVendorKey(vendorKey);
        invoice.setNumberKey(numberKey);
        invoice.setDecisionNote(null);
        boolean duplicateInvoice=false;
        if(!vendorKey.isEmpty() && !numberKey.isEmpty()) {
            List<Invoice> duplicate = invoiceRepository
                    .findByVendorKeyAndNumberKey(vendorKey, numberKey);
            if (duplicate.stream()
                    .anyMatch(existing -> existing.getId() < invoiceId))  {
                duplicateInvoice=true;
                invoice.setDecisionNote("Duplicate invoice detected: matching vendor and invoice number");
            }

        }
        if (res.hasNonNull("invoiceDate")) {
            invoice.setInvoiceDate(
                    java.time.LocalDate.parse(
                            res.get("invoiceDate").asText()
                    )
            );
        }
        if (res.hasNonNull("dueDate")) {
            invoice.setDueDate(
                    java.time.LocalDate.parse(
                            res.get("dueDate").asText()
                    )
            );
        }
        invoice.setCurrency(res.path("currency").asText(null));
        invoice.setBankAccount(res.path("bankAccount").asText(null));
        invoice.setPoNumber(res.path("poNumber").asText(null));
        invoice.setSubtotal(getDecimalOrNull(res, "subtotal"));
        invoice.setTax(getDecimalOrNull(res, "tax"));
        invoice.setTotal(getDecimalOrNull(res, "total"));
        invoice.setEvidence(res);
        invoice.setConfidence(res.path("confidence"));
        JsonNode validationResult=validationClient.validateInvoice(res,duplicateInvoice);
        String validationStatus=validationResult.path("status").asText("AMBER");
        invoice.setStatus(validationStatus);
        if("RED".equals(validationStatus)
           || "AMBER".equals(validationStatus)){
            invoice.setDecision("NEEDS_REVIEW");
        } else invoice.setDecision("PENDING");
        invoiceRepository.save(invoice);
        if ("INVOICE".equals(documentType)) {
            saveLineItems(invoiceId, res.path("lineItems"));
        } else {
            lineItemRepository.deleteByInvoiceId(invoiceId);
        }
        validationFlagRepository.deleteByInvoiceId(invoiceId);
        JsonNode flags=validationResult.path("flags");
        for (JsonNode flag : flags) {
            String message = flag.asText();
            ValidationFlag validationFlag = new ValidationFlag();
            validationFlag.setInvoiceId(invoiceId);
            validationFlag.setSeverity(
                    "RED".equals(validationStatus) ? "RED" : "AMBER"
            );
            validationFlag.setCategory(
                    message.toLowerCase().contains("document type")
                            ? "INVALID_DOCUMENT_TYPE"
                            : message.toLowerCase().contains("duplicate")
                            ? "DUPLICATE"
                            : message.toLowerCase().contains("total")
                            ? "AMOUNT_MISMATCH"
                            : message.toLowerCase().contains("confidence")
                            ? "CONFIDENCE"
                            : "REQUIRED_FIELD"
            );            validationFlag.setMessage(message);
            validationFlagRepository.save(validationFlag);
        }
        return res;
    }

    @Transactional
    public Invoice updateDecision(Long invoiceId, String decision, String note) {
        Invoice invoice = invoiceRepository.findById(invoiceId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Invoice not found"));
        String newDecision = decision.toUpperCase().trim();
        if (!List.of("APPROVED", "REJECTED", "NEEDS_REVIEW")
                .contains(newDecision)) {
            throw new IllegalArgumentException("Invalid decision");
        }
        if ("APPROVED".equals(newDecision)
                && "RED".equals(invoice.getStatus())) {
            throw new IllegalArgumentException(
                    "Cannot approve an invoice with critical validation issues");
        }

        String oldDecision = invoice.getDecision();
        invoice.setDecision(newDecision);
        invoice.setDecisionNote(note);
        invoice.setDecidedAt(Instant.now());
        Invoice savedInvoice = invoiceRepository.save(invoice);
        AuditEvent event = new AuditEvent();
        event.setInvoiceId(invoiceId);
        event.setAction("DECISION_" + newDecision);
        event.setActor("clerk");
        event.setField("decision");
        event.setOldValue(oldDecision);
        event.setNewValue(newDecision);
        event.setNote(note);

        auditEventRepository.save(event);

        return savedInvoice;
    }
    private java.math.BigDecimal getDecimalOrNull(
            JsonNode node, String field) {

        JsonNode value = node.get(field);
        if (value == null || value.isNull()) {
            return null;
        }
        try {
            return value.isNumber()
                    ? value.decimalValue()
                    : new java.math.BigDecimal(value.asText());
        } catch (NumberFormatException exception) {
            return null;
        }
    }
    private void saveLineItems(Long invoiceId, JsonNode lineItems) {
        lineItemRepository.deleteByInvoiceId(invoiceId);

        if (lineItems == null || !lineItems.isArray()) {
            return;
        }

        List<LineItem> items = new ArrayList<>();
        int lineNo = 1;

        for (JsonNode item : lineItems) {
            LineItem lineItem = new LineItem();
            lineItem.setInvoiceId(invoiceId);
            lineItem.setLineNo(lineNo++);
            lineItem.setDescription(item.path("description").asText(null));
            lineItem.setQuantity(getDecimalOrNull(item, "quantity"));
            lineItem.setUnitPrice(getDecimalOrNull(item, "unitPrice"));
            lineItem.setLineTotal(getDecimalOrNull(item, "amount"));

            items.add(lineItem);
        }

        lineItemRepository.saveAll(items);
    }
    public List<AuditEvent> getAuditHistory(Long invoiceId) {
        return auditEventRepository.findByInvoiceIdOrderByCreatedAtDesc(invoiceId);
    }

}
