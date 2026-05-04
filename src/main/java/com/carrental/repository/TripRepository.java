package com.carrental.repository;

import com.carrental.model.Trip;
import com.carrental.storage.JsonFileStore;
import com.fasterxml.jackson.core.type.TypeReference;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class TripRepository {

    private final JsonFileStore jsonFileStore;
    private final Path filePath;

    public TripRepository(JsonFileStore jsonFileStore, @Value("${app.storage.directory:data}") String storageDirectory) {
        this.jsonFileStore = jsonFileStore;
        this.filePath = Path.of(storageDirectory, "trips.json");
    }

    public synchronized List<Trip> findAll() {
        return new ArrayList<>(jsonFileStore.readList(filePath, new TypeReference<>() {
        }));
    }

    public synchronized List<Trip> findRecentTrips(int limit) {
        return findAll().stream()
                .sorted(Comparator.comparing(Trip::getStartDateTime, Comparator.nullsLast(Comparator.naturalOrder())).reversed())
                .limit(limit)
                .toList();
    }

    public synchronized List<Trip> findActiveTrips() {
        return findAll().stream()
                .filter(trip -> trip.getEndOdometer() == null)
                .sorted(Comparator.comparing(Trip::getStartDateTime, Comparator.nullsLast(Comparator.naturalOrder())).reversed())
                .toList();
    }

    public synchronized Optional<Trip> findById(String id) {
        return findAll().stream().filter(trip -> trip.getId() != null && trip.getId().equals(id)).findFirst();
    }

    public synchronized Trip save(Trip trip) {
        List<Trip> trips = findAll();
        if (trip.getId() == null || trip.getId().isBlank()) {
            trip.setId(UUID.randomUUID().toString());
        }

        trips.removeIf(existing -> trip.getId().equals(existing.getId()));
        trips.add(trip);
        jsonFileStore.writeList(filePath, trips);
        return trip;
    }

    public synchronized Trip update(Trip trip) {
        return save(trip);
    }

    public synchronized void deleteById(String id) {
        List<Trip> trips = findAll();
        trips.removeIf(trip -> trip.getId() != null && trip.getId().equals(id));
        jsonFileStore.writeList(filePath, trips);
    }

    public synchronized boolean isEmpty() {
        return jsonFileStore.isEmpty(filePath) || findAll().isEmpty();
    }
}