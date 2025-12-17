package org.raavi.sixrocket.repository;

import lombok.Getter;
import lombok.NonNull;
import lombok.Setter;
import org.raavi.sixrocket.enums.RocketStates;
import org.raavi.sixrocket.interfaces.RocketsRepository;
import org.raavi.sixrocket.model.Rocket;

import java.util.concurrent.ConcurrentHashMap;

@Getter
@Setter
public class RocketsRepositoryDatasource implements RocketsRepository {
    private ConcurrentHashMap<String, Rocket> rockets = new ConcurrentHashMap<>();

    public ConcurrentHashMap<String, Rocket> getAllRockets() {
        return rockets;
    }

    public Rocket getRocket(@NonNull String name) {
        Rocket rocket = rockets.get(name);
        if (rocket == null) {
            throw new IllegalArgumentException("Rocket named '%s' does not exist".formatted(name));
        }

        return rocket;
    }

    public Rocket addRocket(@NonNull String name, @NonNull Rocket rocket) {
        Rocket existing = rockets.putIfAbsent(name, rocket);
        if (existing != null) {
            throw new IllegalArgumentException("Rocket named '%s' already exists".formatted(name));
        }

        return rocket;
    }

    public Rocket changeRocketStatus(@NonNull String name, @NonNull RocketStates newStatus) {
        Rocket existing = rockets.computeIfPresent(name, (key, existingRocket) -> {
            existingRocket.setStatus(newStatus);
            return existingRocket;
        });

        if (existing == null) {
            throw new IllegalArgumentException("Rocket named '%s' does not exist".formatted(name));
        }

        return existing;
    }

    public void deleteRocket(@NonNull String name) {
        if (!rockets.containsKey(name)) {
            throw new IllegalArgumentException("Rocket named '%s' does not exist".formatted(name));
        }

        rockets.remove(name);
    }

    public void clear() {
        rockets.clear();
    }
}
