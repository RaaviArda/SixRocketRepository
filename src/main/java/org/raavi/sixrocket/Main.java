package org.raavi.sixrocket;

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

        rocketService.addRocket("Dragon 1", "Dragon", "Luna 1");
        rocketService.addRocket("Dragon 2", "Dragon", "Luna 1");
        rocketService.addRocket("Red Dragon", "Dragon", "Transit");
        rocketService.addRocket("Dragon XL", "Dragon", "Transit");
        rocketService.addRocket("Falcon Heavy", "Falcon", "Transit");

        rocketService.changeRocketStatus("Dragon XL", "Transit", RocketStates.IN_SPACE);
        rocketService.changeRocketStatus("Falcon Heavy", "Transit", RocketStates.IN_SPACE);

        System.out.println(rocketService.getAllMissionsAsPlainText());
    }
}