
package com.invoiceguard.controller;

import com.invoiceguard.service.InvoiceService;
import com.invoiceguard.storage.InvoiceStorageService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.http.MediaType;
import io.swagger.v3.oas.annotations.Parameter;
import com.invoiceguard.repository.ValidationFlagRepository;
import java.io.IOException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Map;
import com.invoiceguard.repository.LineItemRepository;
@RestController
@RequestMapping("/api/invoices")
public class InvoiceController {

    private final InvoiceStorageService storageService;
    private final InvoiceService invoiceService;
    private final ValidationFlagRepository validationFlagRepository;
    private final LineItemRepository lineItemRepository;
    public InvoiceController(
            InvoiceStorageService storageService,
            InvoiceService invoiceService,
            ValidationFlagRepository validationFlagRepository,
            LineItemRepository lineItemRepository) {
        this.storageService = storageService;
        this.invoiceService = invoiceService;
        this.validationFlagRepository=validationFlagRepository;
        this.lineItemRepository=lineItemRepository;
    }

    @PostMapping(
            value = "/upload",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public ResponseEntity<?> uploadInvoice(
            @Parameter(description = "Invoice PDF or image")
            @RequestPart("file") MultipartFile file) {

        if (file.isEmpty()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Uploaded file is empty"));
        }

        String contentType = file.getContentType();

        if (contentType == null ||
                !(contentType.equals("application/pdf")
                        || contentType.equals("image/png")
                        || contentType.equals("image/jpeg"))) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error",
                            "Only PDF, PNG and JPEG files are supported"));
        }
        try {
            String fileHash = HexFormat.of().formatHex(
                    MessageDigest.getInstance("SHA-256")
                            .digest(file.getBytes())
            );
            var existingInvoice = invoiceService.findByFileHash(fileHash);

            if (existingInvoice.isPresent()) {
                var existing = existingInvoice.get();

                try {
                    storageService.getFilePath(existing.getStoredPath());

                    return ResponseEntity.badRequest()
                            .body(Map.of("error",
                                    "This invoice file has already been uploaded"));

                } catch (IOException missingFile) {

                    String restoredFilename = storageService.store(file);

                    existing.setStoredPath(restoredFilename);
                    invoiceService.saveInvoice(existing);

                    return ResponseEntity.ok(Map.of(
                            "message", "Previously uploaded invoice restored successfully",
                            "invoiceId", existing.getId(),
                            "filename", file.getOriginalFilename(),
                            "storedFilename", restoredFilename,
                            "status", existing.getStatus(),
                            "decision", existing.getDecision()
                    ));
                }
            }
            String storedFileName = storageService.store(file);
            var invoice = invoiceService.createUploadedInvoice(
                    file.getOriginalFilename(),
                    fileHash,
                    storedFileName
            );
            return ResponseEntity.ok(Map.of(
                    "message", "Invoice uploaded successfully",
                    "invoiceId", invoice.getId(),
                    "filename", file.getOriginalFilename(),
                    "storedFilename", storedFileName,
                    "size", file.getSize(),
                    "status", invoice.getStatus(),
                    "decision", invoice.getDecision()
            ));

        } catch (NoSuchAlgorithmException exception) {
            return ResponseEntity.internalServerError()
                    .body(Map.of("error", "Could not calculate file hash"));

        } catch (IllegalArgumentException exception) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", exception.getMessage()));

        } catch (IOException exception) {
            return ResponseEntity.internalServerError()
                    .body(Map.of("error", "Could not save invoice"));
        }
    }
    @GetMapping("/{id}")
    public ResponseEntity<?> getInvoiceById(@PathVariable Long id){
        return invoiceService.getInvoiceById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    @GetMapping("/{id}/flags")
    public ResponseEntity<?> getValidationFlags(@PathVariable Long id){
        if(invoiceService.getInvoiceById(id).isEmpty()){
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(validationFlagRepository.findByInvoiceId(id));
    }
    @GetMapping
    public ResponseEntity<?> getAllInvoices(){
        return ResponseEntity.ok(invoiceService.getAllInvoices());
    }
    @PostMapping("/{id}/extract")
    public ResponseEntity<?> extractInvoice(@PathVariable Long id){
        try{
            return ResponseEntity.ok(invoiceService.extractInvoice(id));
        }catch (IllegalArgumentException exception){
            return ResponseEntity.badRequest()
                    .body(Map.of("error",exception.getMessage()));
        } catch (IOException e) {
            return ResponseEntity.internalServerError()
                    .body(Map.of("error",e.getMessage()));
        }
    }

    @PutMapping("/{id}/decision")
    public ResponseEntity<?> updateDecision(
            @PathVariable Long id,
            @RequestBody Map<String, String> request) {
        try {
            String decision = request.get("decision");
            String note = request.get("note");
            return ResponseEntity.ok(
                    invoiceService.updateDecision(id, decision, note)
            );
        } catch (IllegalArgumentException exception) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", exception.getMessage()));
        }
    }
    @GetMapping("/{id}/line-items")
    public ResponseEntity<?> getLineItems(@PathVariable Long id) {
        if (invoiceService.getInvoiceById(id).isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(
                lineItemRepository.findByInvoiceIdOrderByLineNoAsc(id)
        );
    }
    @GetMapping("/{id}/audit")
    public ResponseEntity<?> getAuditHistory(@PathVariable Long id) {
        if (invoiceService.getInvoiceById(id).isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(
                invoiceService.getAuditHistory(id)
        );
    }
}
