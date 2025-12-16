package org.raavi.sixrocket.enums;

public enum MissionStates {
    SCHEDULED("Scheduled"),
    PENDING("Pending"),
    IN_PROGRESS("In Progress"),
    ENDED("Ended");

    private final String description;

    MissionStates(String description) {
        this.description = description;
    }

    @Override
    public String toString() {
        return description;
    }
}
