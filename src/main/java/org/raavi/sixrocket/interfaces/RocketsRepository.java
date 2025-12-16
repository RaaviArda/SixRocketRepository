package org.raavi.sixrocket.interfaces;

import lombok.NonNull;
import org.raavi.sixrocket.enums.RocketStates;
import org.raavi.sixrocket.model.Rocket;

import java.util.concurrent.ConcurrentHashMap;

public interface RocketsRepository {
    ConcurrentHashMap<String, Rocket> getAllRockets();
    Rocket getRocket(@NonNull String name);
    void addRocket(@NonNull String name, @NonNull Rocket rocket);
    Rocket changeRocketStatus(@NonNull String name, @NonNull RocketStates newStatus);
    void deleteRocket(@NonNull String name);
    void clear();
}
