
package com.invoiceguard.client;

import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

@Component
public class ValidationClient {

    private final RestClient restClient;
    private final String validationServiceUrl;

    public ValidationClient(
            @Value("${app.validation-service.url}") String validationServiceUrl) {

        this.validationServiceUrl = validationServiceUrl;
        this.restClient = RestClient.create();
    }

    public JsonNode validateInvoice(
            JsonNode extraction,
            boolean duplicate) {

        JsonNode confidence = extraction.path("confidence");
        double minConfidence = Math.min(
                Math.min(confidence.path("vendor").asDouble(0),
                        confidence.path("invoiceNumber").asDouble(0)),
                Math.min(confidence.path("invoiceDate").asDouble(0),
                        confidence.path("total").asDouble(0))
        );

        Map<String, Object> request = new HashMap<>();
        request.put("documentType",
                extraction.path("documentType").asText("OTHER"));
        request.put("vendor", extraction.path("vendor").asText(null));
        request.put("invoiceNumber",
                extraction.path("invoiceNumber").asText(null));
        request.put("invoiceDate",
                extraction.path("invoiceDate").asText(null));
        request.put("subtotal", getDecimalOrNull(extraction, "subtotal"));
        request.put("tax", getDecimalOrNull(extraction, "tax"));
        request.put("total", getDecimalOrNull(extraction, "total"));
        request.put("duplicate", duplicate);
        request.put("confidence", minConfidence);

        return restClient.post()
                .uri(validationServiceUrl + "/api/validation/validate")
                .body(request)
                .retrieve()
                .body(JsonNode.class);
    }
    private BigDecimal getDecimalOrNull(JsonNode extraction, String field) {
        JsonNode value = extraction.get(field);
        if (value == null || value.isNull()) {
            return null;
        }
        try {
            return value.isNumber()
                    ? value.decimalValue()
                    : new BigDecimal(value.asText());
        } catch (NumberFormatException exception) {
            return null;
        }
    }
}
