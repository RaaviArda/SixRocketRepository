package org.raavi.sixrocket.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.raavi.sixrocket.enums.MissionStates;
import org.raavi.sixrocket.enums.RocketStates;
import org.raavi.sixrocket.interfaces.MissionRepository;
import org.raavi.sixrocket.interfaces.RocketsRepository;
import org.raavi.sixrocket.model.Mission;
import org.raavi.sixrocket.model.Rocket;

import java.util.LinkedHashMap;
import java.util.concurrent.ConcurrentHashMap;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RocketRepositoryServiceTest {

    @Mock
    private MissionRepository missionRepository;

    @Mock
    private RocketsRepository rocketsRepository;

    @InjectMocks
    private RocketRepositoryService service;

    @Test
    @DisplayName("addMission should delegate to repository")
    void testAddMission() {
        String name = "Mars";
        service.addMission(name);

        verify(missionRepository).addMission(eq(name), any(Mission.class));
    }

    @Test
    @DisplayName("addUnassignedRocket should add to unassigned repository")
    void testAddUnassignedRocket() {
        String rocketName = "Falcon 1";
        String rocketType = "Falcon";

        service.addUnassignedRocket(rocketName, rocketType);

        verify(rocketsRepository).addRocket(eq(rocketName), any(Rocket.class));
        verifyNoInteractions(missionRepository);
    }

    @Test
    @DisplayName("changeUnassignedRocketStatus should change in unassigned repository")
    void testChangeUnassignedRocketStatus() {
        String rocketName = "Falcon 1";
        RocketStates newStatus = RocketStates.IN_REPAIR;

        service.changeUnassignedRocketStatus(rocketName, newStatus);

        verify(rocketsRepository).changeRocketStatus(eq(rocketName), eq(newStatus));
        verifyNoInteractions(missionRepository);
    }

    @Test
    @DisplayName("assignRocketToMission throws exception if rocket doesn't exist")
    void testAssignMissingRocket() {
        when(rocketsRepository.getRocket("Falcon 1")).thenReturn(null);

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
                service.assignRocketToMission("Falcon 1", "Mars")
        );

        assertEquals("Rocket named 'Falcon 1' does not exist", ex.getMessage());
    }

    @Test
    @DisplayName("Mission becomes PENDING if a rocket is IN_REPAIR")
    void testStatusUpdateToPending() {
        String missionName = "Repair Mission";
        String rocketName = "Broken Rocket";

        Mission realMission = Mission.builder()
                .status(MissionStates.SCHEDULED)
                .build();
        Rocket rocket = Rocket.builder()
                .status(RocketStates.IN_REPAIR)
                .build();
        realMission.getRockets().put(rocketName, rocket);

        when(missionRepository.setRocketStatus(eq(missionName), eq(rocketName), any(RocketStates.class)))
                .thenAnswer(invocation -> realMission);

        service.changeMissionRocketStatus(rocketName, missionName, RocketStates.IN_REPAIR);

        assertEquals(MissionStates.PENDING, realMission.getStatus(),
                "Mission with broken rocket should be PENDING");
    }

    @Test
    @DisplayName("Mission becomes IN_PROGRESS if a rocket is IN_SPACE")
    void testStatusUpdateToInProgress() {
        String missionName = "Repair Mission";
        String rocketName = "Broken Rocket";

        Mission realMission = Mission.builder()
                .status(MissionStates.SCHEDULED)
                .build();
        Rocket rocket = Rocket.builder()
                .status(RocketStates.IN_SPACE)
                .build();
        realMission.getRockets().put(rocketName, rocket);

        when(missionRepository.setRocketStatus(eq(missionName), eq(rocketName), any(RocketStates.class)))
                .thenReturn(realMission);

        service.changeMissionRocketStatus(rocketName, missionName, RocketStates.IN_SPACE);

        assertEquals(MissionStates.IN_PROGRESS, realMission.getStatus(),
                "Mission with in-flight rocket should be IN_PROGRESS");
    }

    @Test
    @DisplayName("Mission remains IN_PROGRESS if a rocket is IN_SPACE, even if another is IN_REPAIR")
    void testStatusSpaceOverridesRepair() {
        String missionName = "In Flight Mission";
        String rocketNameInRepair = "Broken Falcon";
        Mission mission = Mission.builder().status(MissionStates.IN_PROGRESS).build();

        mission.getRockets().put("Falcon 1",
                Rocket.builder().type("Falcon").status(RocketStates.IN_SPACE).build());

        mission.getRockets().put(rocketNameInRepair,
                Rocket.builder().type("Falcon").status(RocketStates.IN_REPAIR).build());

        when(missionRepository.setRocketStatus(eq(missionName), eq(rocketNameInRepair), any(RocketStates.class)))
                .thenReturn(mission);

        service.changeMissionRocketStatus(rocketNameInRepair, missionName, RocketStates.IN_REPAIR);

        assertEquals(MissionStates.IN_PROGRESS, mission.getStatus(),
                "Mission should ignore repair status because a rocket is currently in space");
    }

    @Test
    @DisplayName("getAllMissionsSorted sorts by Rocket Count DESC then Name DESC")
    void testSorting() {
        Mission missionSmall = Mission.builder().build();
        Mission missionBig = Mission.builder().build();
        missionBig.getRockets().put("r1", Rocket.builder().build());
        missionBig.getRockets().put("r2", Rocket.builder().build());

        Mission missionMediumZ = Mission.builder().build();
        missionMediumZ.getRockets().put("r3", Rocket.builder().build());

        Mission missionMediumA = Mission.builder().build();
        missionMediumA.getRockets().put("r4", Rocket.builder().build());

        ConcurrentHashMap<String, Mission> repoMap = new ConcurrentHashMap<>();
        repoMap.put("Alpha-Small", missionSmall);
        repoMap.put("Beta-Big", missionBig);
        repoMap.put("Zeta-Medium", missionMediumZ);
        repoMap.put("Gamma-Medium", missionMediumA);

        when(missionRepository.getAllMissions()).thenReturn(repoMap);

        LinkedHashMap<String, Mission> result = service.getAllMissionsSorted();
        Object[] keys = result.keySet().toArray();

        assertEquals("Beta-Big", keys[0], "Biggest fleet first");
        assertEquals("Zeta-Medium", keys[1], "Equal fleet: Z comes before A (due to reversed)");
        assertEquals("Gamma-Medium", keys[2], "Equal fleet: A comes last");
        assertEquals("Alpha-Small", keys[3], "Smallest fleet last");
    }

    @Test
    @DisplayName("getAllMissionsAsPlainText returns correct format")
    void testPlainTextOutput() {
        Mission mission = Mission.builder().status(MissionStates.SCHEDULED).build();
        Rocket rocket = Rocket.builder().type("Falcon").status(RocketStates.ON_GROUND).build();
        mission.getRockets().put("R1", rocket);

        ConcurrentHashMap<String, Mission> repoMap = new ConcurrentHashMap<>();
        repoMap.put("TestMission", mission);

        when(missionRepository.getAllMissions()).thenReturn(repoMap);

        String output = service.getAllMissionsAsPlainText();

        assertTrue(output.contains("- TestMission - Scheduled - Falcon: 1"));
        assertTrue(output.contains("- R1: Falcon - On Ground"));
    }
}