package org.raavi.sixrocket.repository;

import lombok.Getter;
import lombok.NonNull;
import lombok.Setter;
import org.raavi.sixrocket.enums.MissionStates;
import org.raavi.sixrocket.enums.RocketStates;
import org.raavi.sixrocket.interfaces.MissionRepository;
import org.raavi.sixrocket.model.Mission;
import org.raavi.sixrocket.model.Rocket;

import java.util.concurrent.ConcurrentHashMap;

@Getter
@Setter
public class MissionRepositoryDatasource implements MissionRepository {
    private ConcurrentHashMap<String, Mission> missions = new ConcurrentHashMap<>();

    public ConcurrentHashMap<String, Mission> getAllMissions() {
        return missions;
    }

    public Mission getMission(@NonNull String name) throws IllegalArgumentException {
        Mission mission = missions.get(name);
        if (mission == null) {
            throw new IllegalArgumentException("Mission with name '%s' does not exist".formatted(name));
        }

        return mission;
    }

    public Mission addMission(@NonNull String name, @NonNull Mission mission) throws IllegalArgumentException {
        Mission existing = missions.putIfAbsent(name, mission);
        if (existing != null) {
            throw new IllegalArgumentException("Mission with name '%s' already exists".formatted(name));
        }

        return mission;
    }

    public void deleteMission(@NonNull String name) throws IllegalArgumentException {
        if (!missions.containsKey(name)) {
            throw new IllegalArgumentException("Mission with name '%s' does not exist".formatted(name));
        }

        missions.remove(name);
    }

    public Mission addRocketToMission(@NonNull String missionName, @NonNull String rocketName, @NonNull Rocket rocket) {
        Mission mission = missions.computeIfPresent(missionName, (key, existingMission) -> {
            Rocket existing = existingMission.getRockets().putIfAbsent(rocketName, rocket);
            if (existing != null) {
                throw new IllegalArgumentException("Mission '%s' already has rocket named '%s'".formatted(missionName, rocketName));
            }
            return existingMission;
        });

        if (mission == null) {
            throw new IllegalArgumentException("Mission '%s' does not exist".formatted(missionName));
        }
        return mission;
    }

    public Mission setMissionStatus(@NonNull String missionName, @NonNull MissionStates newStatus) {
        Mission existing = missions.computeIfPresent(missionName, (key, existingMission) -> {
            existingMission.setStatus(newStatus);
            return existingMission;
        });

        if (existing == null) {
            throw new IllegalArgumentException("Mission '%s' does not exist".formatted(missionName));
        }

        return existing;
    }

    public Mission setRocketStatus(@NonNull String missionName, @NonNull String rocketName, @NonNull RocketStates newStatus) {
        Mission existing = missions.computeIfPresent(missionName, (missionKey, existingMission) -> {
            Rocket rocket = existingMission.getRockets().computeIfPresent(rocketName, (rocketKey, existingRocket) -> {
                existingRocket.setStatus(newStatus);
                return existingRocket;
            });
            if (rocket == null) {
                throw new IllegalArgumentException("Mission '%s' does not have a rocket named '%s' assigned to it"
                        .formatted(missionName, rocketName));
            }
            return existingMission;
        });

        if (existing == null) {
            throw new IllegalArgumentException("Mission '%s' does not exist".formatted(missionName));
        }
        return existing;
    }

    public void clear() {
        missions.clear();
    }
}
