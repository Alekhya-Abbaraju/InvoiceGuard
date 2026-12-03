
package com.invoiceguard.client;

import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.web.client.RestClient;

import java.nio.file.Path;

@Component
public class ExtractionClient {
    private final RestClient restClient;
    private final String extractionServiceUrl;
    public ExtractionClient(
            @Value("${app.extraction-service.url}") String extractionServiceUrl) {

        this.extractionServiceUrl = extractionServiceUrl;
        this.restClient = RestClient.create();
    }
    public JsonNode extractInvoice(Path filePath) {
        FileSystemResource fileResource =
                new FileSystemResource(filePath);
        HttpHeaders fileHeaders = new HttpHeaders();
        fileHeaders.setContentType(MediaType.APPLICATION_PDF);
        HttpEntity<FileSystemResource> fileEntity =
                new HttpEntity<>(fileResource, fileHeaders);

        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
        body.add("file", fileEntity);

        return restClient.post()
                .uri(extractionServiceUrl + "/api/extraction/extract")
                .contentType(MediaType.MULTIPART_FORM_DATA)
                .body(body)
                .retrieve()
                .body(JsonNode.class);
    }
}
