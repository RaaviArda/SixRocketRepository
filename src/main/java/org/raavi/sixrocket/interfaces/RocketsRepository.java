package org.raavi.sixrocket.interfaces;

import lombok.NonNull;
import org.raavi.sixrocket.enums.RocketStates;
import org.raavi.sixrocket.model.Rocket;

import java.util.concurrent.ConcurrentHashMap;

public interface RocketsRepository {
    ConcurrentHashMap<String, Rocket> getAllRockets();
    Rocket getRocket(@NonNull String name);
    Rocket addRocket(@NonNull String name, @NonNull Rocket rocket);
    void deleteRocket(@NonNull String name);
    Rocket changeRocketStatus(@NonNull String name, @NonNull RocketStates newStatus);
    void clear();
}
