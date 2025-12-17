package org.raavi.sixrocket;

import org.raavi.sixrocket.enums.MissionStates;
import org.raavi.sixrocket.enums.RocketStates;
import org.raavi.sixrocket.repository.MissionRepositoryDatasource;
import org.raavi.sixrocket.repository.RocketsRepositoryDatasource;
import org.raavi.sixrocket.service.RocketRepositoryService;

public class Main {
    public static void main(String[] args) {
        MissionRepositoryDatasource missionData = new MissionRepositoryDatasource();
        RocketsRepositoryDatasource rocketData = new RocketsRepositoryDatasource();

        RocketRepositoryService rocketService = new RocketRepositoryService(missionData, rocketData);

        rocketService.addMission("Mars");
        rocketService.addMission("Luna 1");
        rocketService.addMission("Double Landing");
        rocketService.addMission("Transit");
        rocketService.addMission("Luna 2");
        rocketService.addMission("Vertical Landing");

        rocketService.addRocketToMission("Dragon 1", "Dragon", "Luna 1");
        rocketService.addRocketToMission("Dragon 2", "Dragon", "Luna 1");
        rocketService.addRocketToMission("Red Dragon", "Dragon", "Transit");
        rocketService.addRocketToMission("Dragon XL", "Dragon", "Transit");
        rocketService.addRocketToMission("Falcon Heavy", "Falcon", "Transit");

        rocketService.changeMissionRocketStatus("Dragon XL", "Transit", RocketStates.IN_SPACE);
        rocketService.changeMissionRocketStatus("Falcon Heavy", "Transit", RocketStates.IN_SPACE);

        rocketService.changeMissionStatus("Double Landing", MissionStates.ENDED);
        rocketService.changeMissionStatus("Vertical Landing", MissionStates.ENDED);

        System.out.println(rocketService.getAllMissionsAsPlainText());
    }
}