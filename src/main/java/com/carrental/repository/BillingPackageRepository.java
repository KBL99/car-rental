package com.carrental.repository;

import com.carrental.model.BillingPackage;
import com.carrental.storage.JsonFileStore;
import com.fasterxml.jackson.core.type.TypeReference;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;

import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class BillingPackageRepository {

    private final JsonFileStore jsonFileStore;
    private final Path filePath;

    public BillingPackageRepository(JsonFileStore jsonFileStore, @Value("${app.storage.directory:data}") String storageDirectory) {
        this.jsonFileStore = jsonFileStore;
        this.filePath = Path.of(storageDirectory, "billing-packages.json");
    }

    public synchronized Optional<BillingPackage> findDefaultPackage() {
        List<BillingPackage> packages = jsonFileStore.readList(filePath, new TypeReference<>() {
        });
        if (packages.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(packages.get(0));
    }

    public synchronized BillingPackage save(BillingPackage billingPackage) {
        if (billingPackage.getId() == null || billingPackage.getId().isBlank()) {
            billingPackage.setId(UUID.randomUUID().toString());
        }
        jsonFileStore.writeList(filePath, List.of(billingPackage));
        return billingPackage;
    }

    public synchronized boolean isEmpty() {
        return jsonFileStore.isEmpty(filePath) || findDefaultPackage().isEmpty();
    }
}