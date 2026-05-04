package com.carrental.repository;

import com.carrental.model.Vehicle;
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
public class VehicleRepository {

    private final JsonFileStore jsonFileStore;
    private final Path filePath;

    public VehicleRepository(JsonFileStore jsonFileStore, @Value("${app.storage.directory:data}") String storageDirectory) {
        this.jsonFileStore = jsonFileStore;
        this.filePath = Path.of(storageDirectory, "vehicles.json");
    }

    public synchronized List<Vehicle> findAll() {
        return new ArrayList<>(jsonFileStore.readList(filePath, new TypeReference<>() {
        }));
    }

    public synchronized List<Vehicle> findAvailableVehicles() {
        return findAll().stream().filter(Vehicle::isAvailable).toList();
    }

    public synchronized Optional<Vehicle> findById(String id) {
        return findAll().stream().filter(vehicle -> vehicle.getId() != null && vehicle.getId().equals(id)).findFirst();
    }

    public synchronized Vehicle save(Vehicle vehicle) {
        List<Vehicle> vehicles = findAll();
        if (vehicle.getId() == null || vehicle.getId().isBlank()) {
            vehicle.setId(UUID.randomUUID().toString());
        }

        vehicles.removeIf(existing -> vehicle.getId().equals(existing.getId()));
        vehicles.add(vehicle);
        jsonFileStore.writeList(filePath, vehicles);
        return vehicle;
    }

    public synchronized void deleteById(String id) {
        List<Vehicle> vehicles = findAll();
        vehicles.removeIf(vehicle -> vehicle.getId() != null && vehicle.getId().equals(id));
        jsonFileStore.writeList(filePath, vehicles);
    }

    public synchronized boolean isEmpty() {
        return jsonFileStore.isEmpty(filePath) || findAll().isEmpty();
    }
}