package com.invoiceguard.extraction.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.invoiceguard.extraction.service.GeminiExtractionService;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@RestController
@RequestMapping("/api/extraction")
public class ExtractionController {

    private final GeminiExtractionService extractionService;

    public ExtractionController(
            GeminiExtractionService extractionService) {
        this.extractionService = extractionService;
    }
    @PostMapping(
            value = "/extract",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public ResponseEntity<JsonNode> extractInvoice(
            @RequestPart("file") MultipartFile file)
            throws IOException {

        JsonNode result = extractionService.extractInvoice(file);

        return ResponseEntity.ok(result);
    }
}