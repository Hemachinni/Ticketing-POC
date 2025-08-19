package com.ticketing.model;

public enum Stage {

    OPEN ("Open"),
    ASSIGNED ("Assigned"),
    IN_PROGRESS ("In Progress"),
    HOLD ("On hold"),
    PENDING ("Pending"),
    CLOSED ("Closed");

    private final String name;

    Stage(String name) {this.name = name;}

    public String getName() {return name;}

}
