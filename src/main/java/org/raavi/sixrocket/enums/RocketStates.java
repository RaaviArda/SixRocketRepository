package org.raavi.sixrocket.enums;

public enum RocketStates {
    ON_GROUND("On Ground"),
    IN_SPACE("In Space"),
    IN_REPAIR("In Repair");

    private final String description;

    RocketStates(String description) {
        this.description = description;
    }

    @Override
    public String toString() {
        return description;
    }
}
