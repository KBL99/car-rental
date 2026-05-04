package com.carrental.repository;

import com.carrental.model.Customer;
import com.carrental.storage.JsonFileStore;
import com.fasterxml.jackson.core.type.TypeReference;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class CustomerRepository {

    private final JsonFileStore jsonFileStore;
    private final Path filePath;

    public CustomerRepository(JsonFileStore jsonFileStore, @Value("${app.storage.directory:data}") String storageDirectory) {
        this.jsonFileStore = jsonFileStore;
        this.filePath = Path.of(storageDirectory, "customers.json");
    }

    public synchronized List<Customer> findAll() {
        return new ArrayList<>(jsonFileStore.readList(filePath, new TypeReference<>() {
        }));
    }

    public synchronized Optional<Customer> findById(String id) {
        return findAll().stream().filter(customer -> customer.getId() != null && customer.getId().equals(id)).findFirst();
    }

    public synchronized Optional<Customer> findByName(String name) {
        return findAll().stream().filter(customer -> customer.getName() != null && customer.getName().equalsIgnoreCase(name)).findFirst();
    }

    public synchronized Customer save(Customer customer) {
        List<Customer> customers = findAll();
        if (customer.getId() == null || customer.getId().isBlank()) {
            customer.setId(UUID.randomUUID().toString());
        }

        customers.removeIf(existing -> customer.getId().equals(existing.getId()));
        customers.add(customer);
        jsonFileStore.writeList(filePath, customers);
        return customer;
    }

    public synchronized void deleteById(String id) {
        List<Customer> customers = findAll();
        customers.removeIf(customer -> customer.getId() != null && customer.getId().equals(id));
        jsonFileStore.writeList(filePath, customers);
    }

    public synchronized boolean isEmpty() {
        return jsonFileStore.isEmpty(filePath) || findAll().isEmpty();
    }
}