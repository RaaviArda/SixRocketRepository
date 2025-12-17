package org.raavi.sixrocket.interfaces;

import lombok.NonNull;
import org.raavi.sixrocket.enums.MissionStates;
import org.raavi.sixrocket.enums.RocketStates;
import org.raavi.sixrocket.model.Mission;
import org.raavi.sixrocket.model.Rocket;

import java.util.concurrent.ConcurrentHashMap;

public interface MissionRepository {
    ConcurrentHashMap<String, Mission> getAllMissions();
    Mission getMission(@NonNull String name) throws IllegalArgumentException;
    Mission addMission(@NonNull String name, @NonNull Mission mission) throws IllegalArgumentException;
    void deleteMission(@NonNull String name) throws IllegalArgumentException;
    Mission addRocketToMission(@NonNull String missionName, @NonNull String rocketName, @NonNull Rocket rocket);
    Mission setMissionStatus(@NonNull String missionName, @NonNull MissionStates newStatus);
    Mission setRocketStatus(@NonNull String missionName, @NonNull String rocketName, @NonNull RocketStates newStatus);
    void clear();
}
