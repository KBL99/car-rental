package com.carrental.storage;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.List;

@Component
public class JsonFileStore {

    private final ObjectMapper objectMapper;

    public JsonFileStore(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public synchronized <T> List<T> readList(Path filePath, TypeReference<List<T>> typeReference) {
        ensureParentDirectory(filePath);
        if (Files.notExists(filePath)) {
            return Collections.emptyList();
        }

        try {
            String content = Files.readString(filePath, StandardCharsets.UTF_8).trim();
            if (content.isEmpty()) {
                return Collections.emptyList();
            }
            return objectMapper.readValue(content, typeReference);
        } catch (IOException exception) {
            throw new IllegalStateException("Failed to read storage file: " + filePath, exception);
        }
    }

    public synchronized <T> void writeList(Path filePath, List<T> items) {
        ensureParentDirectory(filePath);
        try {
            objectMapper.writerWithDefaultPrettyPrinter().writeValue(filePath.toFile(), items);
        } catch (IOException exception) {
            throw new IllegalStateException("Failed to write storage file: " + filePath, exception);
        }
    }

    public synchronized boolean isEmpty(Path filePath) {
        return readRaw(filePath).isBlank();
    }

    private String readRaw(Path filePath) {
        ensureParentDirectory(filePath);
        if (Files.notExists(filePath)) {
            return "";
        }
        try {
            return Files.readString(filePath, StandardCharsets.UTF_8);
        } catch (IOException exception) {
            throw new IllegalStateException("Failed to inspect storage file: " + filePath, exception);
        }
    }

    private void ensureParentDirectory(Path filePath) {
        try {
            Path parent = filePath.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
        } catch (IOException exception) {
            throw new IllegalStateException("Failed to create storage directory for: " + filePath, exception);
        }
    }
}