package com.carrental.repository;

import com.carrental.model.CompanyProfile;
import com.carrental.storage.JsonFileStore;
import com.fasterxml.jackson.core.type.TypeReference;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;

import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class CompanyProfileRepository {

    private final JsonFileStore jsonFileStore;
    private final Path filePath;

    public CompanyProfileRepository(JsonFileStore jsonFileStore, @Value("${app.storage.directory:data}") String storageDirectory) {
        this.jsonFileStore = jsonFileStore;
        this.filePath = Path.of(storageDirectory, "company-profile.json");
    }

    public synchronized Optional<CompanyProfile> findCurrent() {
        List<CompanyProfile> profiles = jsonFileStore.readList(filePath, new TypeReference<>() {
        });
        if (profiles.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(profiles.get(0));
    }

    public synchronized CompanyProfile save(CompanyProfile companyProfile) {
        if (companyProfile.getId() == null || companyProfile.getId().isBlank()) {
            companyProfile.setId(UUID.randomUUID().toString());
        }
        jsonFileStore.writeList(filePath, List.of(companyProfile));
        return companyProfile;
    }

    public synchronized boolean isEmpty() {
        return jsonFileStore.isEmpty(filePath) || findCurrent().isEmpty();
    }
}