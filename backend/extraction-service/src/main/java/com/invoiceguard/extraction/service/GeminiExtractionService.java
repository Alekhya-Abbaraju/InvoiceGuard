package com.invoiceguard.extraction.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.HttpClientErrorException;
import java.io.IOException;
import java.util.Base64;
import java.util.Map;
import java.util.List;

@Service
public class GeminiExtractionService {

    @Value("${gemini.api.key}")
    private String apiKey;

    @Value("${gemini.api.url}")
    private String apiUrl;

    private final RestClient restClient;
    private final ObjectMapper objectMapper;

    public GeminiExtractionService(ObjectMapper objectMapper) {
        this.restClient = RestClient.create();
        this.objectMapper = objectMapper;
    }

    public JsonNode extractInvoice(MultipartFile file)
            throws IOException {

        String mimeType = file.getContentType();

        if (mimeType == null ||
                !(mimeType.equals("application/pdf")
                        || mimeType.equals("image/png")
                        || mimeType.equals("image/jpeg"))) {
            throw new IllegalArgumentException(
                    "Only PDF, PNG and JPEG files are supported");
        }

        String base64File = Base64.getEncoder()
                .encodeToString(file.getBytes());

        String prompt = """
                You are an invoice data extraction system.

                Extract information from the provided invoice.

                Return ONLY valid JSON with this structure:
                {
                  "documentType": "INVOICE",
                  "vendor": "string or null",
                  "invoiceNumber": "string or null",
                  "invoiceDate": "YYYY-MM-DD or null",
                  "dueDate": "YYYY-MM-DD or null",
                  "currency": "currency code or null",
                  "subtotal": number or null,
                  "tax": number or null,
                  "total": number or null,
                  "bankAccount": "string or null",
                  "poNumber": "string or null",
                  "lineItems": [
                    {
                      "description": "string",
                      "quantity": number or null,
                      "unitPrice": number or null,
                      "amount": number or null
                    }
                  ],
                  "confidence": {
                    "vendor": number between 0 and 1,
                    "invoiceNumber": number between 0 and 1,
                    "invoiceDate": number between 0 and 1,
                    "total": number between 0 and 1
                  }
                }

                Rules:
                - The documentType field is mandatory and must ALWAYS be present.
                - Its value must be exactly one of: INVOICE, RECEIPT, CREDIT_NOTE, RESUME, CONTRACT, OTHER.
                - For a supplier invoice, documentType MUST be INVOICE.
                - Never omit documentType from the JSON response.
                - First identify the actual document type.
                - Use INVOICE only for a supplier invoice requesting payment.
                - Use RECEIPT for proof of a completed transaction.
                - Use CREDIT_NOTE for a document that reduces or reverses an invoice amount.
                - Use RESUME for CVs or job application documents.
                - Use CONTRACT for agreements or legal contracts.
                - Use OTHER for unrelated documents.
                - Never classify a resume or unrelated document as INVOICE.
                - If the document type is uncertain, use OTHER.
                - Never invent missing values.
                - Use null when a value cannot be found.
                - Preserve the original invoice values.
                - Return numeric values without currency symbols.
                - Do not calculate or guess missing totals.
                - Extract only information visible in the document.
                """;
        Map<String, Object> requestBody = Map.of(
                "contents", List.of(
                        Map.of(
                                "parts", List.of(
                                        Map.of("text", prompt),
                                        Map.of(
                                                "inline_data",
                                                Map.of(
                                                        "mime_type", mimeType,
                                                        "data", base64File
                                                )
                                        )
                                )
                        )
                ),
                "generationConfig", Map.of(
                        "temperature", 0,
                        "responseMimeType", "application/json"
                )
        );

        JsonNode response = null;

        for (int attempt = 1; attempt <= 3; attempt++) {
            try {
                response = restClient.post()
                        .uri(apiUrl)
                        .header("x-goog-api-key", apiKey)
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(requestBody)
                        .retrieve()
                        .body(JsonNode.class);
                break;
            } catch (HttpServerErrorException |
                     HttpClientErrorException exception) {
                int status = exception.getStatusCode().value();

                if ((status != 503 && status != 429) || attempt == 3) {
                    throw exception;
                }

                System.out.println(
                        "Gemini temporarily unavailable. Retry "
                                + (attempt + 1) + " of 3 in 2 seconds..."
                );

                try {
                    Thread.sleep(2000);
                } catch (InterruptedException interruptedException) {
                    Thread.currentThread().interrupt();
                    throw new IllegalStateException(
                            "Gemini retry interrupted", interruptedException);
                }
            }
        }
        JsonNode extractedText = response
                .path("candidates")
                .path(0)
                .path("content")
                .path("parts")
                .path(0)
                .path("text");

        if (extractedText.isMissingNode() ||
                extractedText.isNull()) {
            throw new IllegalStateException(
                    "Gemini returned an empty extraction response");
        }

        return objectMapper.readTree(extractedText.asText());
    }
}
