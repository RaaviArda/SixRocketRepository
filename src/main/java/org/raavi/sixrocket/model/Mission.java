package org.raavi.sixrocket.model;

import lombok.Builder;
import lombok.Data;
import org.raavi.sixrocket.enums.MissionStates;

import java.util.concurrent.ConcurrentHashMap;

@Data
@Builder
public class Mission {
    @Builder.Default
    private MissionStates status = MissionStates.SCHEDULED;

    @Builder.Default
    private ConcurrentHashMap<String, Rocket> rockets = new ConcurrentHashMap<>();
}
