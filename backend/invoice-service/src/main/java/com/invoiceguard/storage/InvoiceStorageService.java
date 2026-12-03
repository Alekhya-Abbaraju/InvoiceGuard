
package com.invoiceguard.storage;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

@Service
public class InvoiceStorageService {

    private final Path storageLocation;

    public InvoiceStorageService(
            @Value("${app.storage.directory:./data/uploads}") String storageDirectory) {

        this.storageLocation = Paths.get(storageDirectory)
                .toAbsolutePath()
                .normalize();

        try {
            Files.createDirectories(this.storageLocation);
        } catch (IOException exception) {
            throw new IllegalStateException(
                    "Could not initialize invoice storage", exception);
        }
    }

    public String store(MultipartFile file) throws IOException {

        String originalFilename = file.getOriginalFilename();

        String extension = "";
        if (originalFilename != null &&
                originalFilename.lastIndexOf('.') >= 0) {
            extension = originalFilename.substring(
                    originalFilename.lastIndexOf('.'));
        }

        String storedFilename = UUID.randomUUID() + extension;

        Path destination = storageLocation.resolve(storedFilename)
                .normalize();

        if (!destination.startsWith(storageLocation)) {
            throw new IOException("Invalid file path");
        }
        Files.copy(file.getInputStream(), destination);
        return storedFilename;
    }
    public Path getFilePath(String storedFilename) throws IOException{
        Path filePath=storageLocation.resolve(storedFilename).normalize();
        if(!filePath.startsWith(storageLocation)) throw new IOException("Invalid file path");
        if(!Files.exists(filePath)) throw new IOException("Invoice file not found");
        return filePath;
    }

}