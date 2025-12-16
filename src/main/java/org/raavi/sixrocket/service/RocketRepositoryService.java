package org.raavi.sixrocket.service;

import lombok.NonNull;
import org.raavi.sixrocket.enums.MissionStates;
import org.raavi.sixrocket.enums.RocketStates;
import org.raavi.sixrocket.interfaces.MissionRepository;
import org.raavi.sixrocket.interfaces.RocketsRepository;
import org.raavi.sixrocket.model.Mission;
import org.raavi.sixrocket.model.Rocket;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;

public class RocketRepositoryService {
    private final MissionRepository currentMissions;
    private final RocketsRepository unassignedRockets;

    public RocketRepositoryService(MissionRepository missionRepository,
                                   RocketsRepository rocketsRepository)
    {
        this.currentMissions = missionRepository;
        this.unassignedRockets = rocketsRepository;
    }

    public void addMission(@NonNull String name) {
        Mission newMission = Mission.builder()
                .build();

        currentMissions.addMission(name, newMission);
    }

    public void addRocket(@NonNull String name, String type, String missionName) {
        Rocket.RocketBuilder builder = Rocket.builder();
        if (type != null) {
            builder.type(type);
        }
        Rocket newRocket = builder.build();
        if (missionName == null) {
            unassignedRockets.addRocket(name, newRocket);
            return;
        }

        Mission mission = currentMissions.addRocketToMission(missionName, name, newRocket);
        recalculateMissionStatus(mission);
    }

    public void assignRocketToMission(@NonNull String rocketName, @NonNull String missionName) {
        Rocket rocket = unassignedRockets.getRocket(rocketName);
        if (rocket == null) {
            throw new IllegalArgumentException("Rocket named '%s' does not exist".formatted(rocketName));
        }

        Mission mission = currentMissions.addRocketToMission(missionName, rocketName, rocket);
        recalculateMissionStatus(mission);
    }

    public void changeRocketStatus(@NonNull String rocketName, String missionName, @NonNull RocketStates newStatus) {
        if (missionName != null) {
            Mission mission = currentMissions.setRocketStatus(missionName, rocketName, newStatus);
            recalculateMissionStatus(mission);
            return;
        }

        unassignedRockets.changeRocketStatus(rocketName, newStatus);
    }

    public void changeMissionStatus(@NonNull String missionName, @NonNull MissionStates newStatus) {
        currentMissions.setMissionStatus(missionName, newStatus);
    }

    public LinkedHashMap<String, Mission> getAllMissionsSorted() {
        return currentMissions.getAllMissions().entrySet().stream()
                .sorted(
                        Comparator.<Map.Entry<String, Mission>>comparingInt(e -> e.getValue().getRockets().size())
                                .thenComparing(Map.Entry::getKey)
                                .reversed()
                )
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue,
                        (e1, e2) -> e1,
                        LinkedHashMap::new
                ));
    }

    public String getAllMissionsAsPlainText() {
        StringBuilder sb = new StringBuilder();

        currentMissions.getAllMissions().entrySet().stream()
                .sorted(
                        Comparator.<Map.Entry<String, Mission>>comparingInt(e -> e.getValue().getRockets().size())
                                .thenComparing(Map.Entry::getKey)
                                .reversed()
                )
                .forEach(missionEntry -> {
                    String missionName = missionEntry.getKey();
                    Mission mission = missionEntry.getValue();

                    String typeSummary = mission.getRockets().values().stream()
                            .collect(Collectors.groupingBy(Rocket::getType, Collectors.counting()))
                            .entrySet().stream()
                            .sorted(Map.Entry.comparingByKey())
                            .map(e -> e.getKey() + ": " + e.getValue())
                            .collect(Collectors.joining(", "));

                    sb.append(String.format("- %s - %s - %s%n",
                            missionName,
                            mission.getStatus(),
                            typeSummary.isEmpty() ? "No rockets" : typeSummary));

                    mission.getRockets().entrySet().stream()
                            .sorted(Map.Entry.comparingByKey())
                            .forEach(rocketEntry -> {
                                String rName = rocketEntry.getKey();
                                Rocket r = rocketEntry.getValue();
                                sb.append(String.format("  - %s: %s - %s%n",
                                        rName,
                                        r.getType(),
                                        r.getStatus()));
                            });
                });

        return sb.toString();
    }

    private void recalculateMissionStatus(Mission mission) {
        if (mission.getStatus() == MissionStates.ENDED) {
            return;
        }

        if (mission.getRockets().isEmpty()) {
            mission.setStatus(MissionStates.SCHEDULED);
            return;
        }

        boolean areRocketsInSpace = mission.getRockets().values().stream()
                .anyMatch(r -> r.getStatus() == RocketStates.IN_SPACE);

        if (areRocketsInSpace) {
            mission.setStatus(MissionStates.IN_PROGRESS);
            return;
        }

        boolean areRocketsInRepair = mission.getRockets().values().stream()
                .anyMatch(r -> r.getStatus() == RocketStates.IN_REPAIR);

        if (areRocketsInRepair) {
            mission.setStatus(MissionStates.PENDING);
        } else {
            mission.setStatus(MissionStates.IN_PROGRESS);
        }
    }
}
