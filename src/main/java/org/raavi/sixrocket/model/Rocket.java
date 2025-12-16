package org.raavi.sixrocket.model;

import lombok.Builder;
import lombok.Data;
import org.raavi.sixrocket.enums.RocketStates;

@Data
@Builder
public class Rocket {
    @Builder.Default
    private String type = "Dragon";

    @Builder.Default
    private RocketStates status = RocketStates.ON_GROUND;
}
